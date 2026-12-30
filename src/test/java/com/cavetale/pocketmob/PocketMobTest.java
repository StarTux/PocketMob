package com.cavetale.pocketmob;

import com.cavetale.mytems.item.pocketmob.PocketMobType;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.junit.Assert;
import org.junit.Test;

public final class PocketMobTest {
    private static final int CUSTOM_MODEL_DATA = 908301;

    /**
     * Every mob needs an entry in two enums in Mytems.  This fails
     * after a Minecraft update and lists the missing lines.
     */
    @Test
    public void testMissing() {
        final List<String> mytems = new ArrayList<>();
        final List<String> pocketMobTypes = new ArrayList<>();
        for (EntityType entityType : EntityType.values()) {
            if (MobType.mobTypeOf(entityType) == null) continue;
            if (PocketMobType.of(entityType) != null) continue;
            mytems.add("    POCKET_" + entityType + "(PocketMob.class, " + getSpawnEgg(entityType)
                       + ", " + CUSTOM_MODEL_DATA + ", (char) 0, POCKET_MOB),");
            pocketMobTypes.add("    " + entityType + "(Mytems.POCKET_" + entityType + ", EntityType." + entityType + "),");
        }
        Assert.assertTrue("Missing in com.cavetale.mytems.Mytems:\n" + String.join("\n", mytems)
                          + "\nMissing in com.cavetale.mytems.item.pocketmob.PocketMobType:\n" + String.join("\n", pocketMobTypes),
                          mytems.isEmpty());
    }

    @Test
    public void test() throws Exception {
        for (EntityType entityType : EntityType.values()) {
            if (entityType.getEntityClass() == null) continue;
            final MobType mobType = MobType.mobTypeOf(entityType);
            final MobType guess;
            try {
                guess = MobType.guessMobType(entityType);
            } catch (IllegalStateException ise) {
                continue;
            }
            Assert.assertTrue(entityType + ": " + mobType + " != " + guess, mobType == guess);
        }
    }

    private void dumpNonLivingEntities() {
        for (EntityType ent : EntityType.values()) {
            Class<?> clazz = ent.getEntityClass();
            if (clazz == null) continue;
            if (LivingEntity.class.isAssignableFrom(clazz)) continue;
            System.err.println("Not living entity: " + ent);
        }
    }

    private void printEntityTypes(PrintStream out) throws Exception {
        for (String entityType : sorted(MobType.NO_MOB_TYPE)) {
            out.println("    case " + entityType + ":");
        }
        out.println("        return null;");
        for (MobType mobType : MobType.values()) {
            for (String entityType : sorted(mobType.entityTypes)) {
                out.println("   case " + entityType + ":");
            }
            out.println("        return MobType." + mobType + ";");
        }
    }

    private List<String> sorted(Collection<EntityType> typeCollection) {
        List<String> list = new ArrayList<>(typeCollection.size());
        for (EntityType type : typeCollection) list.add(type.name());
        Collections.sort(list);
        return list;
    }

    private Material getSpawnEgg(final EntityType entityType) {
        final Material material = Material.getMaterial(entityType.name() + "_SPAWN_EGG");
        return material != null
            ? material
            : getIrregularSpawnEgg(entityType);
    }

    private Material getIrregularSpawnEgg(EntityType type) {
        switch (type) {
        case ILLUSIONER:
            return Material.VINDICATOR_SPAWN_EGG;
        case GIANT:
            return Material.ZOMBIE_SPAWN_EGG;
        default:
            throw new IllegalStateException("No egg: " + type);
        }
    }
}
