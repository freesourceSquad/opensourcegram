/*

 This is the source code of exteraGram for Android.

 We do not and cannot prevent the use of our code,
 but be respectful and credit the original author.

 Copyright @exteraGram, 2022-2026

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.exteragram.messenger.plugins.utils

import com.exteragram.messenger.plugins.updates.SignedArtifact
import com.exteragram.messenger.plugins.updates.sha256Hex
import org.telegram.messenger.FileLog
import java.io.File
import java.util.zip.ZipFile

object SdkSignature {

    private const val PUBLIC_KEY =
        "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAER7oj20N/vwmRC/Zig0lX/xOQvh6kSkPOhuoZlIm7IYHyY0qo3YqMGVfGqjjqX4ZcsGiDy91ELUEElv3bCSfHTg=="

    private const val PAYLOAD_PREFIX = "extera-pysdk"

    private const val ENGINE = "elyxcore/_plugin_engine.pyc"

    /** An SDK built before the TL classes were generated imports TLRPC.Update, which is gone, and can't start. */
    private const val ENGINE_MARKER = "TLGen_Update"

    private fun isEngineCompatible(engine: ByteArray) =
        String(engine, Charsets.ISO_8859_1).contains(ENGINE_MARKER)

    private fun isArchiveCompatible(archive: File): Boolean {
        val compatible = ZipFile(archive).use { zip ->
            zip.getEntry(ENGINE)?.let { entry -> isEngineCompatible(zip.getInputStream(entry).use { it.readBytes() }) } ?: false
        }
        if (!compatible) FileLog.e("Python SDK is built for the old TL classes")
        return compatible
    }

    /** False only for an installed SDK that is known to be made for the old TL classes. */
    @JvmStatic
    fun isInstalledSdkCompatible(sdkDir: File): Boolean {
        val engine = File(sdkDir, ENGINE)
        return try {
            !engine.exists() || isEngineCompatible(engine.readBytes())
        } catch (e: Exception) {
            FileLog.e("Failed to read the installed Python SDK", e)
            true
        }
    }

    @JvmStatic
    fun verify(archive: File, version: String?, abi: String?, signature: String?): Boolean {
        if (version.isNullOrEmpty() || abi.isNullOrEmpty() || signature.isNullOrEmpty()) {
            FileLog.e("Python SDK update is not signed")
            return false
        }
        if (!archive.exists()) {
            FileLog.e("Python SDK archive to verify does not exist")
            return false
        }

        return try {
            SignedArtifact.verify(PUBLIC_KEY, "$PAYLOAD_PREFIX|$version|$abi|${archive.sha256Hex()}", signature).also { valid ->
                if (!valid) FileLog.e("Python SDK signature does not match ($version, $abi)")
            } && isArchiveCompatible(archive)
        } catch (e: Exception) {
            FileLog.e("Failed to verify Python SDK signature", e)
            false
        }
    }
}
