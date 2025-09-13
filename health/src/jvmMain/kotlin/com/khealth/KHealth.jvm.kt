package com.khealth

actual class KHealth {
    actual fun initialise() {
    }

    actual val isHealthStoreAvailable: Boolean
        get() = false

    actual suspend fun checkPermissions(vararg permissions: KHPermission): Set<KHPermission> {
        TODO("Not yet implemented")
    }

    actual suspend fun requestPermissions(vararg permissions: KHPermission): Set<KHPermission> {
        TODO("Not yet implemented")
    }

    actual suspend fun writeRecords(vararg records: KHRecord): KHWriteResponse {
        TODO("Not yet implemented")
    }

    actual suspend fun readRecords(request: KHReadRequest): List<KHRecord> {
        TODO("Not yet implemented")
    }
}