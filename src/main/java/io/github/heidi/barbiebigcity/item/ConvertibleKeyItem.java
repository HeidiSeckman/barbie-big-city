package io.github.heidi.barbiebigcity.item;

import io.github.heidi.barbiebigcity.entity.ModEntities;
import io.github.heidi.barbiebigcity.entity.PinkConvertibleEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

public class ConvertibleKeyItem extends Item {
    public ConvertibleKeyItem(Settings settings) { super(settings); }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (!context.getWorld().isClient) {
            BlockPos pos = context.getBlockPos().up();
            PinkConvertibleEntity car = new PinkConvertibleEntity(ModEntities.PINK_CONVERTIBLE, context.getWorld());
            car.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, context.getPlayerYaw(), 0);
            context.getWorld().spawnEntity(car);
        }
        return ActionResult.SUCCESS;
    }
}
