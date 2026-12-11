// Defines their profile details.
package com.olive.app.data.account

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName
import com.google.firebase.functions.FirebaseFunctions
import com.olive.app.data.network.asStringKeyedMap
import com.olive.app.data.network.decodeJsonObject
import com.olive.app.data.network.encodeToJsonObject
import com.olive.app.data.network.optionalInt
import com.olive.app.data.network.optionalString
import com.olive.app.security.*
import com.olive.app.security.InputPolicy
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.serialization.builtins.SetSerializer
import kotlinx.serialization.builtins.serializer

private open class BoundedCoordinateSerializer(
    name: String,
    private val min: Double,
    private val max: Double,
) : KSerializer<Double?> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor(name, PrimitiveKind.DOUBLE)

    /**
     * Serializes the nullable double coordinate.
     *
     * @param encoder Encoder that writes the optional coordinate to the output.
     * @param value The optional geographic coordinate to serialize.
     */
    @OptIn(ExperimentalSerializationApi::class)
    override fun serialize(encoder: Encoder, value: Double?) {
        if (value == null) encoder.encodeNull() else encoder.encodeDouble(value)
    }

    /**
     * Deserializes the coordinate, ensuring it falls within bounded limits.
     *
     * @param decoder Decoder that reads the coordinate, either as JSON or as a plain double.
     * @return The decoded coordinate, or null if the stored value is absent or out of bounds.
     */
    override fun deserialize(decoder: Decoder): Double? {
        val jsonDecoder = decoder as? JsonDecoder
        val parsed = if (jsonDecoder != null) {
            val element = jsonDecoder.decodeJsonElement()
            if (element is JsonNull) null
            else (element as? JsonPrimitive)?.let { it.doubleOrNull ?: it.content.toDoubleOrNull() }
        } else {
            runCatching { decoder.decodeDouble() }.getOrNull()
        }
        return parsed?.takeIf { it.isFinite() && it in min..max }
    }
}

private object LatitudeSerializer : BoundedCoordinateSerializer("Latitude", -90.0, 90.0)
private object LongitudeSerializer : BoundedCoordinateSerializer("Longitude", -180.0, 180.0)

object AccountRoleSerializer : KSerializer<AccountRole> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("AccountRole", PrimitiveKind.STRING)
    /**
     * Serializes the account role name.
     *
     * @param encoder Encoder that writes the role name.
     * @param value The account role to store by name.
     */
    override fun serialize(encoder: Encoder, value: AccountRole) = encoder.encodeString(value.name)
    /**
     * Deserializes the account role from stored representation.
     *
     * @param decoder Decoder that supplies the stored role name.
     * @return The account role reconstructed from storage.
     */
    override fun deserialize(decoder: Decoder): AccountRole = AccountRole.fromStored(decoder.decodeString())
}

object CoverTypeSerializer : KSerializer<CoverType> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("CoverType", PrimitiveKind.STRING)
    /**
     * Serializes the cover type name.
     *
     * @param encoder Encoder that writes the cover type name.
     * @param value The cover app selection to store by name.
     */
    override fun serialize(encoder: Encoder, value: CoverType) = encoder.encodeString(value.name)
    /**
     * Deserializes the cover type from stored representation.
     *
     * @param decoder Decoder that supplies the stored cover type name.
     * @return The cover app reconstructed from storage.
     */
    override fun deserialize(decoder: Decoder): CoverType = CoverType.fromStored(decoder.decodeString())
}

private object SafeContactListSerializer : KSerializer<List<SafeContact>> {
    override val descriptor: SerialDescriptor = ListSerializer(SafeContact.serializer()).descriptor
    /**
     * Serializes the list of safe contacts.
     *
     * @param encoder Encoder that writes the contact list.
     * @param value The contacts to encode in the saved profile.
     */
    override fun serialize(encoder: Encoder, value: List<SafeContact>) =
        encoder.encodeSerializableValue(ListSerializer(SafeContact.serializer()), value)

    /**
     * Deserializes the list of safe contacts, discarding invalid entries.
     *
     * @param decoder Decoder that supplies the stored contact list, either as JSON or as a generic value.
     * @return The valid contacts decoded from the stored list.
     */
    override fun deserialize(decoder: Decoder): List<SafeContact> {
        val jsonDecoder = decoder as? JsonDecoder
            ?: return decoder.decodeSerializableValue(ListSerializer(SafeContact.serializer()))
        val array = jsonDecoder.decodeJsonElement() as? JsonArray ?: return emptyList()
        return array.mapNotNull { element ->
            if (element !is JsonObject) null
            else runCatching { jsonDecoder.json.decodeFromJsonElement(SafeContact.serializer(), element) }.getOrNull()
        }
    }
}

// A trusted person can optionally be linked to one explicitly accepted chat friend.
@Serializable
data class SafeContact(
    val id: String = "",
    val name: String = "",
    val details: String = "",
    val safeToStay: Boolean = false,
    val linkedUid: String = "",
    val relationship: String = ""
)

// The account role decides which onboarding flow and app shell this person receives.
@Serializable(with = AccountRoleSerializer::class)
enum class AccountRole(val title: String, val description: String) {
    USER("User", "The person using the private cover and safe app"),
    SAFE_CONTACT("Safe Contact", "A trusted person helping someone"),
    STAFF("Staff", "An organization staff member"),
    ADMIN("Admin", "An organization leader who oversees staff");

    companion object {
        /**
         * Rebuilds an account role from its stored text value.
         *
         * @param value Stored role name, such as USER or STAFF.
         */
        fun fromStored(value: String) = entries.firstOrNull { it.name == value } ?: USER
    }
}

// Pick the visible cover here. Add another option before wiring its screen and launcher icon.
@Serializable(with = CoverTypeSerializer::class)
enum class CoverType(val title: String) {
    NEWS("Daily Digest"), FITNESS("Olive Fitness");

    companion object {
        /**
         * Rebuilds an account profile from its stored JSON fields.
         *
         * @param value Stored cover type name, such as NEWS or FITNESS.
         */
        fun fromStored(value: String) = entries.firstOrNull { it.name == value } ?: FITNESS
    }
}

// This is the complete account profile. Cover screens only get the small, normal-looking subset they need.
@Serializable
data class UserProfile(
    val username: String = "",
    val fullName: String = "",
    val affectedNames: String = "",
    val abuserName: String = "",
    val dob: String = "",
    val language: String = "",
    val situation: String = "",
    val region: String = "",
    val triggerHash: String = "",
    @Serializable(with = SafeContactListSerializer::class)
    val contacts: List<SafeContact> = emptyList(),
    val address: DeliveryAddress = DeliveryAddress(),
    val coverType: CoverType = CoverType.FITNESS,
    val role: AccountRole = AccountRole.USER,
    val email: String = "",
    val emailCommunicationConsent: Boolean = false,
    val phone: String = "",
    val safetyIntake: SafetyPlanIntake = SafetyPlanIntake(),
) {
    /**
     * Converts this account record into fields that Firebase can store.
     *
     * @return Map of profile fields keyed by their Firebase field names.
     */
    fun toMap(): Map<String, Any> = mapOf(
        "address" to address.toMap(),
        "username" to username,
        "fullName" to fullName,
        "affectedNames" to affectedNames,
        "abuserName" to abuserName,
        "dob" to dob,
        "language" to language,
        "situation" to situation,
        "region" to region,
        "triggerHash" to triggerHash,
        "contacts" to contacts.map {
            mapOf(
                "id" to it.id,
                "name" to it.name,
                "details" to it.details,
                "safeToStay" to it.safeToStay,
                "linkedUid" to it.linkedUid,
                "relationship" to it.relationship
            )
        },
        "coverType" to coverType.name,
        "role" to role.name,
        "email" to email,
        "emailCommunicationConsent" to emailCommunicationConsent,
        "phone" to phone,
        "safetyIntake" to safetyIntake.toMap(),
    )

    /**
     * Converts this profile into JSON for protected storage.
     *
     * @return JSON object holding the profile fields.
     */
    fun toJson(): JSONObject = encodeToJsonObject()

    companion object {
        /**
         * Decodes a user profile from a JSON object.
         *
         * @return Profile decoded from the JSON object.
         */
        fun fromJson(j: JSONObject): UserProfile = j.decodeJsonObject()
    }
}

// Firebase uses the uid behind the scenes while the human sticks with their username.
data class AccountIdentity(val uid: String, val username: String)

// Failed attempts remember when something happened, never which PIN somebody tried.
data class FailedAttempt(val id: String, val timestamp: Long)

// General location details used by profiles, safety resources, maps, and emergency reports.
@Serializable
data class DeliveryAddress(
    val line1: String = "", val line2: String = "", val city: String = "",
    val province: String = "", val postalCode: String = "", val country: String = "Canada",
    @Serializable(with = LatitudeSerializer::class)
    val latitude: Double? = null,
    @Serializable(with = LongitudeSerializer::class)
    val longitude: Double? = null,
) {
    val locationValid
        get() = city.isNotBlank() && listOf(
            line1,
            line2,
            city,
            province,
            postalCode,
            country
        ).all { it.length <= 160 }
    val valid
        get() = line1.isNotBlank() && city.isNotBlank() && province.isNotBlank() && postalCode.isNotBlank() && country.isNotBlank()
                && listOf(
            line1,
            line2,
            city,
            province,
            postalCode,
            country
        ).all { it.length <= 160 }
    val label get() = if (valid) "$line1, $city" else ""
    val generalLocation
        get() = listOf(city, province, country).filter { it.isNotBlank() }.joinToString(", ")

    /**
     * Converts this account record into fields that Firebase can store.
     *
     * @return Map of address fields, with coordinates only when they are set.
     */
    fun toMap(): Map<String, Any> = buildMap {
        put("line1", line1)
        put("line2", line2)
        put("city", city)
        put("province", province)
        put(
            "postalCode",
            postalCode
        )
        put("country", country)
        latitude?.let { put("latitude", it) }
        longitude?.let { put("longitude", it) }
    }

    companion object {
        /**
         * Decodes an address from JSON, or returns an empty address when the input is null.
         *
         * @return Address decoded from the JSON object, or an empty address.
         */
        fun fromJson(j: JSONObject?): DeliveryAddress =
            if (j == null) DeliveryAddress() else j.decodeJsonObject()
    }
}

// Loads staff and admin accounts for the management screen.

data class AccountCounts(
    val users: Int = 0,
    val safeContacts: Int = 0,
    val staff: Int = 0,
    val admins: Int = 0,
    val openTickets: Int = 0,
    val closedTickets: Int = 0,
)

data class AdminAccountSummary(
    val uid: String,
    val username: String,
    val role: AccountRole,
    val fullName: String,
    val email: String,
    val phone: String,
    val profileComplete: Boolean,
    val protected: Boolean,
    val assignedUsers: Int = 0,
    val safetyPlans: Int = 0,
    val completedSafetyPlans: Int = 0,
    val supportChats: Int = 0,
    val closedSupportChats: Int = 0,
)

data class AdminAccountDraft(
    val username: String,
    val password: String,
    val role: AccountRole,
    val fullName: String = "",
    val dob: String = "",
    val email: String = "",
    val phone: String = "",
    val language: String = "",
    val city: String = "",
    val affectedNames: String = "",
    val abuserName: String = "",
    val situation: String = "",
)

// Admin actions go through callable Functions so account deletion and role checks never trust the phone.
class AdminRepository(private val functions: FirebaseFunctions = FirebaseFunctions.getInstance("northamerica-northeast1")) {


    /**
     * Fetches and parses one view from the adminListAccounts callable function.
     *
     * @param view Backend projection view (`SUMMARY`, `ACCOUNTS`, or `STAFF`).
     * @return Parsed account counts and matching account summaries.
     */
    private suspend fun fetchAdminAccounts(view: String): Pair<AccountCounts, List<AdminAccountSummary>> =
        parseAdminAccounts(
            functions.getHttpsCallable("adminListAccounts")
                .call(mapOf("view" to view)).await().data
        )

    /**
     * Loads only dashboard totals so sign in does not download every organization account.
     */
    suspend fun summary(): AccountCounts = fetchAdminAccounts("SUMMARY").first

    /**
     * Loads account rows only after the administrator opens the account directory.
     */
    suspend fun accounts(): List<AdminAccountSummary> = fetchAdminAccounts("ACCOUNTS").second

    /**
     * Loads staff rows and calculated workloads only on the Staff management screen.
     */
    suspend fun staffAccounts(): List<AdminAccountSummary> = fetchAdminAccounts("STAFF").second

    /**
     * Calls the protected backend to create a staff or admin account.
     */
    suspend fun create(value: AdminAccountDraft) {
        functions.getHttpsCallable("adminCreateAccount").call(adminAccountPayload(value)).await()
    }

    /**
     * Calls the protected backend to delete an allowed staff or admin account.
     *
     * @param uid UID of the staff or admin account to delete.
     */
    suspend fun delete(uid: String) {
        functions.getHttpsCallable("adminDeleteAccount")
            .apply { setTimeout(120, java.util.concurrent.TimeUnit.SECONDS) }
            .call(mapOf("uid" to uid)).await()
    }

    /**
     * Saves the organization profile so account storage can load it again.
     */
    suspend fun completeOrganizationProfile(
        fullName: String,
        dob: String,
        email: String,
        phone: String
    ): UserProfile {
        val result = functions.getHttpsCallable("completeOrganizationProfile").call(
            mapOf(
                "fullName" to fullName, "dob" to dob, "email" to email, "phone" to phone,
            )
        ).await().data.asStringKeyedMap()["profile"].asStringKeyedMap()
        FirebaseAuth.getInstance().currentUser?.reload()?.await()
        return UserProfile.fromJson(JSONObject(result))
    }
}

/**
 * Converts untrusted callable output into safe values before the admin screen reads it.
 */
internal fun parseAdminAccounts(raw: Any?): Pair<AccountCounts, List<AdminAccountSummary>> {
    val root = raw.asStringKeyedMap()
    val counts = root["counts"].asStringKeyedMap()
    val tickets = root["tickets"].asStringKeyedMap()
    val rows = root["accounts"] as? List<*> ?: emptyList<Any>()
    return AccountCounts(
        counts.optionalInt("USER"),
        counts.optionalInt("SAFE_CONTACT"),
        counts.optionalInt("STAFF"),
        counts.optionalInt("ADMIN"),
        tickets.optionalInt("open"),
        tickets.optionalInt("closed"),
    ) to rows.mapNotNull { row ->
        row.asStringKeyedMap().takeIf { it.isNotEmpty() }?.let { value ->
            AdminAccountSummary(
                value.optionalString("uid"),
                value.optionalString("username"),
                AccountRole.fromStored(value.optionalString("role")),
                value.optionalString("fullName"),
                value.optionalString("email"),
                value.optionalString("phone"),
                value["profileComplete"] == true,
                value["protected"] == true,
                value.optionalInt("assignedUsers").coerceAtLeast(0),
                value.optionalInt("safetyPlans").coerceAtLeast(0),
                value.optionalInt("completedSafetyPlans").coerceAtLeast(0),
                value.optionalInt("supportChats").coerceAtLeast(0),
                value.optionalInt("closedSupportChats").coerceAtLeast(0),
            )
        }
    }
}

/**
 * Builds the exact server request for an account created from the admin screen.
 *
 * @return Request map sent to the adminCreateAccount callable.
 */
internal fun adminAccountPayload(value: AdminAccountDraft): Map<String, Any> = mapOf(
    "username" to value.username,
    "password" to value.password,
    "role" to value.role.name,
    "fullName" to value.fullName,
    "dob" to value.dob,
    "email" to value.email,
    "phone" to value.phone,
    "language" to value.language,
    "region" to value.city,
    "affectedNames" to value.affectedNames,
    "abuserName" to value.abuserName,
    "situation" to value.situation,
    "address" to mapOf(
        "line1" to "",
        "line2" to "",
        "city" to value.city,
        "province" to "",
        "postalCode" to "",
        "country" to "Canada"
    ),
)

// Loads and saves offline account profiles.

// Handy for emulator testing, same account flow, but nothing leaves this installation.
class LocalAccountRepository(private val vault: EncryptedVault) : AccountRepository {
    /**
     * Uses one protected-storage key for the local account profile.
     *
     * @param username Username to normalize into the storage key.
     * @param role Role that prefixes the storage key.
     */
    private fun key(username: String, role: AccountRole) =
        "${role.name}:${InputPolicy.username(username)}"

    /**
     * Creates an encrypted local account for emulator or offline testing.
     *
     * @param username Username for the new local account.
     * @param password Password that is verified and stored only as a verifier.
     * @param role Role stored as part of the local account key.
     */
    override suspend fun create(username: String, password: String, role: AccountRole) =
        withContext(Dispatchers.IO) {
            require(InputPolicy.validUsername(username)) { "Invalid username" }
            require(InputPolicy.validAccountPassword(password, username)) { "Invalid password" }
            val identity =
                AccountIdentity(UUID.randomUUID().toString(), InputPolicy.username(username))
            val verifier = SecretVerifier.create(password)
            vault.update { root ->
                val accounts = root.child("accounts")
                val normalized = InputPolicy.username(username)
                val usernameTaken = accounts.has(normalized) || AccountRole.entries.any {
                    accounts.has(key(normalized, it))
                }
                check(!usernameTaken) { "Account unavailable" }
                accounts.put(
                    key(username, role),
                    JSONObject().put("uid", identity.uid).put("passwordVerifier", verifier)
                )
            }
            identity
        }

    /**
     * Authenticates the account.
     *
     * @param username Username entered for sign in.
     * @param password Password checked against the stored verifier.
     * @param role Role used to find the local account record.
     */
    override suspend fun authenticate(username: String, password: String, role: AccountRole) =
        withContext(Dispatchers.IO) {
            val normalized = InputPolicy.username(username)
            val accounts = vault.read().optJSONObject("accounts")
            val account = accounts?.optJSONObject(key(username, role))
                ?: if (role == AccountRole.USER) accounts?.optJSONObject(normalized) else null
            // Perform the KDF for unknown usernames too, avoiding a cheap username timing oracle.
            val verifier = account?.getString("passwordVerifier")
                ?: SecretVerifier.create("unavailable-account")
            check(
                SecretVerifier.matches(
                    password,
                    verifier
                ) && account != null
            ) { "Sign-in failed" }
            AccountIdentity(account.getString("uid"), normalized)
        }

    /**
     * Loads the stored profile for the signed in account from the local vault.
     *
     * @param identity Identity whose UID selects the stored profile.
     */
    override suspend fun profile(identity: AccountIdentity) = withContext(Dispatchers.IO) {
        vault.read().optJSONObject("profiles")?.optJSONObject(identity.uid)
            ?.let(UserProfile::fromJson)
    }

    /**
     * Saves the account profile in the selected account repository.
     *
     * @param identity Identity whose UID keys the saved profile.
     * @param profile Profile to store in the local vault.
     */
    override suspend fun saveProfile(identity: AccountIdentity, profile: UserProfile) =
        withContext(Dispatchers.IO) {
            vault.update { it.child("profiles").put(identity.uid, profile.toJson()) }
        }

    /**
     * Adds one account activity record to storage.
     *
     * @param identity Identity that owns the record. Local accounts do not keep history.
     */
    override suspend fun saveHistoryRecord(identity: AccountIdentity, record: HistoryRecord) = Unit
    /**
     * Loads private activity history records for this account.
     *
     * @param identity Identity whose history is requested. Local accounts keep no history.
     */
    override suspend fun historyRecords(identity: AccountIdentity) = emptyList<HistoryRecord>()
    /**
     * Re-encrypts this account after its password changes.
     *
     * @param identity Identity whose password is changed.
     */
    override suspend fun changePassword(
        identity: AccountIdentity,
        currentPassword: String,
        newPassword: String
    ) = withContext(Dispatchers.IO) {
        require(
            InputPolicy.validAccountPassword(
                newPassword,
                identity.username
            )
        ) { "Invalid password" }
        vault.update { root ->
            val records = root.getJSONObject("accounts")
            val account = AccountRole.entries.asSequence()
                .mapNotNull { records.optJSONObject(key(identity.username, it)) }
                .firstOrNull { it.optString("uid") == identity.uid } ?: records.getJSONObject(
                identity.username
            )
            check(
                account.getString("uid") == identity.uid && SecretVerifier.matches(
                    currentPassword,
                    account.getString("passwordVerifier")
                )
            ) { "Current password is incorrect" }
            account.put("passwordVerifier", SecretVerifier.create(newPassword))
        }
    }

    /**
     * Returns the authenticated account UID.
     */
    override fun authenticatedUid(): String? = null
    /**
     * Checks the username and password, then returns the matching account.
     */
    override fun authenticatedUsername(): String? = null
    /**
     * Signs out the current account.
     */
    override fun signOut() = Unit
}

// Defines Firebase account and profile records.

// Firestore account data. Property annotations preserve the existing cloud field names.
data class User(
    // Firestore fills this value from the document ID.
    @DocumentId
    val uid: String = "",
    val username: String = "",
    val fullName: String = "",
    val affectedNames: String = "",
    val dob: String = "",
    val language: String = "",
    val situation: String = "",
    val region: String = "",
    val triggerHash: String = "",
    val contacts: List<Contact> = emptyList(),
    val address: Address? = null,

    @PropertyName("cover_app")
    val coverApp: String = "",
)

data class Contact(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val details: String = ""
)

data class Address(
    val line1: String = "",
    val line2: String = "",
    val city: String = "",
    val province: String = "",
    val postalCode: String = "",
    val country: String = ""
)

enum class AccountSetupStep { PersonalProfile, PrivateTrigger, DevicePin, OrganizationProfile, Ready }

// Account rules stay pure here so sign in aliases and first login routing can be unit tested without Firebase.
object AccountPolicy {
    /**
     * Converts a username into its internal sign in email.
     *
     * @param role Role that selects the sign in email domain.
     */
    fun signInEmail(identifier: String, role: AccountRole): String {
        val value = identifier.trim()
        if (role in setOf(AccountRole.STAFF, AccountRole.ADMIN) && '@' in value) {
            return value.lowercase()
        }
        val domain = when (role) {
            AccountRole.USER -> "users.olive.invalid"
            AccountRole.SAFE_CONTACT -> "safe.olive.invalid"
            AccountRole.STAFF -> "staff.olive.invalid"
            AccountRole.ADMIN -> "admin.olive.invalid"
        }
        return "${InputPolicy.username(value)}@$domain"
    }

    /**
     * Recreates the hidden email format used by older personal accounts.
     *
     * @param username Username whose legacy sign in email is built.
     */
    fun legacyUserEmail(username: String) = "${InputPolicy.username(username)}@users.olive.invalid"

    /**
     * Finds missing personal details that must be completed before using the safe app.
     */
    fun personalProfileNeedsSetup(value: UserProfile) =
        value.fullName.isBlank() || !InputPolicy.validDob(value.dob) ||
            value.language.isBlank() || !value.address.locationValid

    /**
     * Finds missing staff or admin details that must be completed before opening their portal.
     */
    fun organizationProfileNeedsSetup(value: UserProfile) =
        value.fullName.isBlank() || !InputPolicy.validDob(value.dob) ||
            value.email.isBlank() || value.email.endsWith(".olive.invalid", true)

    /**
     * Returns the setup rules for the selected account role.
     *
     * @param profile Profile to check, or null when none has been saved.
     * @param role Role that selects the setup steps required.
     */
    fun nextSetup(profile: UserProfile?, role: AccountRole): AccountSetupStep {
        if (profile == null) {
            return if (role in setOf(AccountRole.STAFF, AccountRole.ADMIN)) {
                AccountSetupStep.OrganizationProfile
            } else AccountSetupStep.PersonalProfile
        }
        return when (role) {
            AccountRole.USER -> when {
                personalProfileNeedsSetup(profile) -> AccountSetupStep.PersonalProfile
                profile.triggerHash.isBlank() -> AccountSetupStep.PrivateTrigger
                else -> AccountSetupStep.DevicePin
            }
            AccountRole.SAFE_CONTACT ->
                if (personalProfileNeedsSetup(profile)) AccountSetupStep.PersonalProfile else AccountSetupStep.Ready
            AccountRole.STAFF, AccountRole.ADMIN ->
                if (organizationProfileNeedsSetup(profile)) AccountSetupStep.OrganizationProfile else AccountSetupStep.Ready
        }
    }
}

/**
 * Incident dates describe past events. Malformed or future dates must be corrected explicitly.
 */
internal fun parseIncidentDate(value: String, today: LocalDate = LocalDate.now()): LocalDate? {
    val text = value.trim()
    if (!text.matches(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}"))) return null
    return runCatching { LocalDate.parse(text) }.getOrNull()
        ?.takeIf { it.year >= 1 && !it.isAfter(today) }
}

enum class ImmigrationStatus {
    PREFER_NOT_TO_SAY,
    CITIZEN,
    PERMANENT_RESIDENT,
    TEMPORARY_OR_SPONSORED,
    REFUGEE_OR_CLAIMANT,
    UNDOCUMENTED_OR_UNCERTAIN,
}

enum class DependantNeed {
    CHILDREN,
    ELDER_OR_ADULT_DEPENDANT,
    PETS,
}

enum class FinancialSituation {
    PREFER_NOT_TO_SAY,
    INDEPENDENT,
    SHARED_OR_MONITORED,
    NO_INDEPENDENT_ACCESS,
}

enum class TransportSituation {
    PREFER_NOT_TO_SAY,
    OWN_VEHICLE,
    PUBLIC_TRANSIT,
    NEEDS_RIDE_SUPPORT,
}

enum class SafetyCircumstance {
    LEGAL_OR_COURT_ORDERS,
    MARRIAGE_OR_PARENTING,
    PRESCRIPTIONS_OR_MEDICAL,
    SHARED_LEASE_OR_MORTGAGE,
}

enum class AbuseType {
    PHYSICAL,
    EMOTIONAL_OR_PSYCHOLOGICAL,
    FINANCIAL,
    DIGITAL_OR_STALKING,
    SEXUAL,
    CULTURAL_OR_IMMIGRATION,
}

private open class SafeEnumSerializer<T : Enum<T>>(
    serialName: String,
    private val defaultValue: T,
    private val parse: (String) -> T?,
) : KSerializer<T> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor(serialName, PrimitiveKind.STRING)

    /**
     * Serializes the enum entry by its name.
     *
     * @param encoder Encoder that writes the enum name.
     * @param value Enum option to store by name.
     */
    override fun serialize(encoder: Encoder, value: T) = encoder.encodeString(value.name)

    /**
     * Deserializes the enum entry, falling back to [defaultValue] when unrecognized.
     *
     * @param decoder Decoder that supplies the stored enum name.
     * @return The decoded enum constant, or the configured fallback when the stored name is unknown.
     */
    override fun deserialize(decoder: Decoder): T {
        val raw = (decoder as? JsonDecoder)?.let { json ->
            (json.decodeJsonElement() as? JsonPrimitive)?.takeIf { it.isString }?.content
        } ?: runCatching { decoder.decodeString() }.getOrNull()
        return raw?.let(parse) ?: defaultValue
    }
}

private open class SafeEnumSetSerializer<T : Enum<T>>(
    serialName: String,
    private val parse: (String) -> T?,
) : KSerializer<Set<T>> {
    override val descriptor: SerialDescriptor = SetSerializer(String.serializer()).descriptor

    /**
     * Serializes the enum set as a sorted list of enum names.
     *
     * @param encoder Encoder that writes the selected names as a list.
     * @param value Selected enum options to store as names.
     */
    override fun serialize(encoder: Encoder, value: Set<T>) =
        encoder.encodeSerializableValue(ListSerializer(String.serializer()), value.map { it.name }.sorted())

    /**
     * Deserializes a JSON array of enum names into a set, ignoring unknown entries.
     *
     * @param decoder Decoder that supplies the stored list of enum names.
     * @return The set of recognized options from the stored enum names.
     */
    override fun deserialize(decoder: Decoder): Set<T> {
        val json = decoder as? JsonDecoder
            ?: return decoder.decodeSerializableValue(ListSerializer(String.serializer())).mapNotNull(parse).toSet()
        val array = json.decodeJsonElement() as? JsonArray ?: return emptySet()
        return array.mapNotNull { element ->
            val name = (element as? JsonPrimitive)?.takeIf { it.isString }?.content ?: return@mapNotNull null
            parse(name)
        }.toSet()
    }
}

/**
 * Returns the enum constant matching [name], or null when unrecognized.
 *
 * @param T Enum type whose constants are searched.
 * @param name The stored enum constant name to look up.
 * @return The matching enum constant, or null when the name is unknown.
 */
private inline fun <reified T : Enum<T>> enumOrNull(name: String): T? =
    enumValues<T>().firstOrNull { it.name == name }

object ImmigrationStatusSerializer : KSerializer<ImmigrationStatus> by SafeEnumSerializer(
    "ImmigrationStatus",
    ImmigrationStatus.PREFER_NOT_TO_SAY,
    ::enumOrNull,
)

object FinancialSituationSerializer : KSerializer<FinancialSituation> by SafeEnumSerializer(
    "FinancialSituation",
    FinancialSituation.PREFER_NOT_TO_SAY,
    ::enumOrNull,
)

object TransportSituationSerializer : KSerializer<TransportSituation> by SafeEnumSerializer(
    "TransportSituation",
    TransportSituation.PREFER_NOT_TO_SAY,
    ::enumOrNull,
)

object DependantNeedSetSerializer : KSerializer<Set<DependantNeed>> by SafeEnumSetSerializer(
    "DependantNeedSet",
    ::enumOrNull,
)

object SafetyCircumstanceSetSerializer : KSerializer<Set<SafetyCircumstance>> by SafeEnumSetSerializer(
    "SafetyCircumstanceSet",
    ::enumOrNull,
)

object AbuseTypeSetSerializer : KSerializer<Set<AbuseType>> by SafeEnumSetSerializer(
    "AbuseTypeSet",
    ::enumOrNull,
)

/**
 * Private onboarding questionnaire answers that tailor the user's initial safety plan documents and steps.
 */
@Serializable
data class SafetyPlanIntake(
    val completed: Boolean = false,
    @Serializable(with = AbuseTypeSetSerializer::class)
    val abuseTypes: Set<AbuseType> = emptySet(),
    @Serializable(with = ImmigrationStatusSerializer::class)
    val immigrationStatus: ImmigrationStatus = ImmigrationStatus.PREFER_NOT_TO_SAY,
    @Serializable(with = DependantNeedSetSerializer::class)
    val dependants: Set<DependantNeed> = emptySet(),
    @Serializable(with = FinancialSituationSerializer::class)
    val financialSituation: FinancialSituation = FinancialSituation.PREFER_NOT_TO_SAY,
    @Serializable(with = TransportSituationSerializer::class)
    val transportSituation: TransportSituation = TransportSituation.PREFER_NOT_TO_SAY,
    @Serializable(with = SafetyCircumstanceSetSerializer::class)
    val circumstances: Set<SafetyCircumstance> = emptySet(),
) {
    val hasAnySelection: Boolean
        get() = abuseTypes.isNotEmpty() ||
            immigrationStatus != ImmigrationStatus.PREFER_NOT_TO_SAY ||
            dependants.isNotEmpty() ||
            financialSituation != FinancialSituation.PREFER_NOT_TO_SAY ||
            transportSituation != TransportSituation.PREFER_NOT_TO_SAY ||
            circumstances.isNotEmpty()

    /**
     * Converts questionnaire answers into a plain map for structured Firebase profile storage.
     *
     * @return Map containing the serialized safety-intake fields.
     */
    fun toMap(): Map<String, Any> = mapOf(
        "completed" to completed,
        "abuseTypes" to abuseTypes.map { it.name }.sorted(),
        "immigrationStatus" to immigrationStatus.name,
        "dependants" to dependants.map { it.name }.sorted(),
        "financialSituation" to financialSituation.name,
        "transportSituation" to transportSituation.name,
        "circumstances" to circumstances.map { it.name }.sorted(),
    )
}
