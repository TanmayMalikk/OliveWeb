//[app](../../../../index.md)/[com.olive.app.data.account](../../index.md)/[PrivateEntry](../index.md)/[Companion](index.md)/[fromJson](from-json.md)

# fromJson

[release]\
fun [fromJson](from-json.md)(value: [JSONObject](https://developer.android.com/reference/kotlin/org/json/JSONObject.html)): [PrivateEntry](../index.md)

Reads an entry from JSON. The ID and body fields are required, and attachments and coordinates are normalized.

#### Return

Entry decoded with blank attachments and non-finite coordinates removed.

#### Parameters

release

| | |
|---|---|
| value | JSON object holding the saved entry fields. |