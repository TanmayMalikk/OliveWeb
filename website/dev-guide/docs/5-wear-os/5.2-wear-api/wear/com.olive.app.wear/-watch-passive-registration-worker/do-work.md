//[wear](../../../index.md)/[com.olive.app.wear](../index.md)/[WatchPassiveRegistrationWorker](index.md)/[doWork](do-work.md)

# doWork

[release]\
open override fun [doWork](do-work.md)(): [ListenableWorker.Result](https://developer.android.com/reference/kotlin/androidx/work/ListenableWorker.Result.html)

Registers the passive step and heart-rate listeners that the permissions allow.

#### Return

Success after registration or a permission refusal, retry on other errors.