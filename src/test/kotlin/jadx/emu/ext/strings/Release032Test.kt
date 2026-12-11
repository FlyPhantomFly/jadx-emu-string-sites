package jadx.emu.ext.strings

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.slf4j.Logger
import org.slf4j.helpers.NOPLogger
import java.lang.reflect.Proxy
import java.nio.file.Files

/** Version, config, report and control-flow checks added in 0.3.2. */
class Release032Test {

    @Test fun theLoggedVersionIsTheBuildVersion() {
        assertEquals(System.getProperty("stringSites.version"), STRING_SITES_VERSION)
    }

    @Test fun aBadConfigValueIsReportedWithItsKeyAndTheDefaultIsKept() {
        val dir = Files.createTempDirectory("sites-cfg")
        Files.writeString(dir.resolve("string-sites.properties"), "autoAnalyze=yes\nmaxSteps=lots\nhelperMinConstantSites=4\n")
        val warnings = ArrayList<String>()
        val log = Proxy.newProxyInstance(Logger::class.java.classLoader, arrayOf(Logger::class.java)) { _, m, args ->
            if (m.name == "warn") warnings.add(args.joinToString(" ") { if (it is Array<*>) it.joinToString(" ") else it.toString() })
            if (m.returnType == java.lang.Boolean.TYPE) false else null
        } as Logger
        val cfg = StringSitesExtension.Config.load(dir, log)
        assertEquals(4, cfg.settings.helperMinConstantSites)
        assertEquals(2_000_000, cfg.settings.limits.maxSteps)
        assertTrue(warnings.any { it.contains("maxSteps") && it.contains("lots") }, warnings.toString())
        assertTrue(warnings.any { it.contains("autoAnalyze") && it.contains("yes") }, warnings.toString())
    }

    @Test fun jumpTargetsAreTheRealTargetsOnly() {
        val src = EmuTestDex.assemble(
            ".class public Lfx/J;\n.super Ljava/lang/Object;\n" +
                ".method public static f(I)I\n    .registers 2\n    const/4 v0, 0\n    add-int/2addr p0, v0\n    if-eqz p0, :z\n    const/4 v0, 1\n    return v0\n    :z\n    const/4 v0, 2\n    return v0\n.end method\n",
        )
        val m = src.allMethods().single { it.ref.name == "f" }
        val br = m.insns.first { it.opcode.name.startsWith("IF_") }
        assertTrue(br.offset > 0)
        val z = br.target
        assertEquals(setOf(z), Sinks.jumpTargets(m))
    }
}
