package com.shelzndev.autotool

import org.bukkit.Material
import org.bukkit.Tag
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockDamageEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.plugin.java.JavaPlugin

class AutoTool : JavaPlugin(), Listener {

    override fun onEnable() {
        server.pluginManager.registerEvents(this, this)
    }

    @EventHandler
    fun onBlockDamage(event: BlockDamageEvent) {
        val player = event.player
        val blockType = event.block.type

        val currentItem = player.inventory.itemInMainHand
        if (isToolSuitable(currentItem, blockType)) return

        val toolType = getToolType(blockType) ?: return

        val slot = findBestToolSlot(player.inventory.contents, toolType)
        if (slot != -1) {
            if (slot in 0..8) {
                player.inventory.heldItemSlot = slot
            } else {
                val active = player.inventory.heldItemSlot
                val toolItem = player.inventory.getItem(slot)
                val replaced = player.inventory.getItem(active)
                player.inventory.setItem(active, toolItem)
                player.inventory.setItem(slot, replaced)
            }
        }
    }

    private fun getToolType(material: Material): String? {
        if (isShearBlock(material)) return "SHEARS"

        return when {
            Tag.MINEABLE_PICKAXE.isTagged(material) -> "PICKAXE"
            Tag.MINEABLE_AXE.isTagged(material) -> "AXE"
            Tag.MINEABLE_SHOVEL.isTagged(material) -> "SHOVEL"
            Tag.MINEABLE_HOE.isTagged(material) -> "HOE"
            else -> null
        }
    }


    private fun isShearBlock(mat: Material): Boolean {
        val name = mat.name
        return when {
            mat.name.endsWith("_LEAVES") ||
                    mat == Material.AZALEA ||
                    mat == Material.FLOWERING_AZALEA ||
                    mat == Material.VINE ||
                    mat == Material.COBWEB ||
                    mat == Material.BEE_NEST ||
                    mat == Material.BEEHIVE ||
                    mat == Material.SEA_PICKLE ||
                    name.contains("_WOOL") -> true
            else -> false
        }
    }


    private fun isToolSuitable(item: ItemStack?, block: Material): Boolean {
        if (item == null) return false
        val name = item.type.name
        return when {
            Tag.MINEABLE_PICKAXE.isTagged(block) && name.endsWith("_PICKAXE") -> true
            Tag.MINEABLE_AXE.isTagged(block) && name.endsWith("_AXE") -> true
            Tag.MINEABLE_SHOVEL.isTagged(block) && name.endsWith("_SHOVEL") -> true
            Tag.MINEABLE_HOE.isTagged(block) && name.endsWith("_HOE") -> true
            isShearBlock(block) && name == "SHEARS" -> true
            else -> false
        }
    }

    private fun findBestToolSlot(contents: Array<ItemStack?>, toolType: String): Int {
        val tiers = listOf("NETHERITE", "DIAMOND", "IRON", "STONE", "GOLD", "WOOD", "WOODEN")

        for (tier in tiers) {
            for (i in 0..8) {
                val item = contents.getOrNull(i) ?: continue
                if (matchesTool(item.type.name, toolType, tier)) return i
            }
        }

        for (tier in tiers) {
            for (i in contents.indices) {
                if (i in 0..8) continue
                val item = contents.getOrNull(i) ?: continue
                if (matchesTool(item.type.name, toolType, tier)) return i
            }
        }

        return -1
    }

    private fun matchesTool(itemName: String, toolType: String, tier: String): Boolean {
        return when (toolType) {
            "SHEARS" -> itemName == "SHEARS"
            else -> itemName.endsWith("_$toolType") && itemName.contains(tier)
        }
    }
}