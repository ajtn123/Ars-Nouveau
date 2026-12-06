package com.hollingsworth.arsnouveau.api.client;

import com.hollingsworth.arsnouveau.api.entity.IDecoratable;
import com.hollingsworth.arsnouveau.api.item.ICosmeticItem;
import com.hollingsworth.arsnouveau.client.renderer.entity.EntityItemLayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

public class CosmeticRenderUtil {
    public static <T extends LivingEntity & IDecoratable> List<EntityItemLayer.Attachment> attachments(T entity) {
        var stack = entity.getCosmeticItem();
        if (stack.getItem() instanceof ICosmeticItem cosmetic) {
            return List.of(new EntityItemLayer.Attachment(cosmetic.getBone(entity), stack,
                    cosmetic.getTransformType(), cosmetic.getTranslations(entity), cosmetic.getScaling(entity)));
        }
        return List.of();
    }
}
