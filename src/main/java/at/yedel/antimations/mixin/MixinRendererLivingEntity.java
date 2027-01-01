package at.yedel.antimations.mixin;



import at.yedel.antimations.config.AntimationsConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;



@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntity<T extends EntityLivingBase> {
    // limbSwingAmount -> cancel
    // limbSwing -> weirder
    @ModifyExpressionValue(method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityLivingBase;prevLimbSwingAmount:F"))
    private float antimations$cancelLimbAnimations$prev(float original, @Local(argsOnly = true) T entity) {
        return antimations$cancelLimbAnimations(original, entity);
    }

    @ModifyExpressionValue(method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityLivingBase;limbSwingAmount:F"))
    private float antimations$cancelLimbAnimations$current(float original, @Local(argsOnly = true) T entity) {
        return antimations$cancelLimbAnimations(original, entity);
    }

    @ModifyExpressionValue(method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityLivingBase;limbSwing:F"))
    private float antimations$weirderLimbAnimations(float original, @Local(argsOnly = true) T entity) {
        if (AntimationsConfig.getInstance().enabled && (entity instanceof EntityPlayerSP ? AntimationsConfig.getInstance().weirderOwnLimbMovements : AntimationsConfig.getInstance().weirderOtherLimbMovements)) {
            return original * AntimationsConfig.getInstance().weirderLimbScalingMultiplier;
        }
        return original;
    }

    @Unique
    private float antimations$cancelLimbAnimations(float original, T entity) {
        if (AntimationsConfig.getInstance().enabled && (entity instanceof EntityPlayerSP ? AntimationsConfig.getInstance().cancelOwnLimbMovements : AntimationsConfig.getInstance().cancelOtherLimbMovements)) {
            return original * AntimationsConfig.getInstance().cancelLimbScalingMultiplier;
        }
        return original;
    }
}
