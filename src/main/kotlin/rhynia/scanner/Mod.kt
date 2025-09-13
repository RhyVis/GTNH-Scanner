package rhynia.scanner

import cpw.mods.fml.common.Mod
import cpw.mods.fml.common.Mod.EventHandler
import cpw.mods.fml.common.event.FMLLoadCompleteEvent
import gregtech.api.GregTechAPI
import org.apache.logging.log4j.LogManager
import java.io.File
import kotlin.time.measureTime

internal const val MOD_ID = "zzzScanner"
internal const val MOD_NAME = "Scanner"

internal val Logger by lazy { LogManager.getLogger(MOD_NAME) }

@Suppress("SpellCheckingInspection", "UNUSED")
@Mod(
    modid = MOD_ID,
    name = MOD_NAME,
    version = "z",
    modLanguageAdapter = "net.shadowfacts.forgelin.KotlinAdapter",
    dependencies = "required-after:forgelin;required-after:gregtech;after:*;",
    acceptedMinecraftVersions = "[1.7.10]",
)
object Scanner {
    @EventHandler
    fun completeInit(event: FMLLoadCompleteEvent) {
        Logger.info("Scanning MTEs...")
        measureTime {
            buildList {
                GregTechAPI.METATILEENTITIES.forEachIndexed { i, mte ->
                    if (mte != null) {
                        this +=
                            i to
                            "${mte.metaName},${mte.localName},${mte.javaClass.name},${mte.javaClass.protectionDomain.codeSource.location}"
                    }
                    sortBy { it.first }
                }
            }.let { list ->
                File("mte_ids.csv").writeText(
                    "id,name,localName,className,classLocation\n" +
                        list.joinToString("\n") { "${it.first},${it.second}" },
                )
            }
        }.also {
            Logger.info("MTE scan complete in ${it.inWholeMilliseconds} ms, file saved as mte_ids.csv")
        }
    }
}
