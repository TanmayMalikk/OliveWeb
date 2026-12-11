//[app](../../../index.md)/[com.olive.app.data.location](../index.md)/[LocationRoute](index.md)

# LocationRoute

[release]\
data class [LocationRoute](index.md)(val coordinates: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[RouteCoordinate](../-route-coordinate/index.md)&gt;, val distanceMeters: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html), val durationSeconds: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html), val directions: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[RouteDirection](../-route-direction/index.md)&gt;)

## Constructors

| | |
|---|---|
| [LocationRoute](-location-route.md) | [release]<br>constructor(coordinates: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[RouteCoordinate](../-route-coordinate/index.md)&gt;, distanceMeters: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html), durationSeconds: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html), directions: [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[RouteDirection](../-route-direction/index.md)&gt;) |

## Properties

| Name | Summary |
|---|---|
| [coordinates](coordinates.md) | [release]<br>val [coordinates](coordinates.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[RouteCoordinate](../-route-coordinate/index.md)&gt; |
| [directions](directions.md) | [release]<br>val [directions](directions.md): [List](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.collections/-list/index.html)&lt;[RouteDirection](../-route-direction/index.md)&gt; |
| [distanceMeters](distance-meters.md) | [release]<br>val [distanceMeters](distance-meters.md): [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html) |
| [durationSeconds](duration-seconds.md) | [release]<br>val [durationSeconds](duration-seconds.md): [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html) |

## Functions

| Name | Summary |
|---|---|
| [nextDirection](next-direction.md) | [release]<br>fun [nextDirection](next-direction.md)(latitude: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html), longitude: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html)): [RouteDirection](../-route-direction/index.md)?<br>Finds the next turn after the route point closest to the user's location. |
| [progress](progress.md) | [release]<br>fun [progress](progress.md)(latitude: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html), longitude: [Double](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-double/index.html)): [RouteProgress](../-route-progress/index.md)<br>Estimates the distance and time left from the nearest route point. |