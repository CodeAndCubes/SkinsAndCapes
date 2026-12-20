package com.codeandcubes.mc1710;

import com.codeandcubes.core.platform.ResolvedSkin;
import com.codeandcubes.core.resolve.GameIdentity;
import com.codeandcubes.core.skin.SkinModel;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

public class ModelPlayer17 extends ModelBiped {

    public ModelRenderer bipedBodyWear;
    public ModelRenderer bipedLeftArmwear;
    public ModelRenderer bipedRightArmwear;
    public ModelRenderer bipedLeftLegwear;
    public ModelRenderer bipedRightLegwear;

    private final ModelRenderer vanillaHead = bipedHead;
    private final ModelRenderer vanillaHeadwear = bipedHeadwear;
    private final ModelRenderer vanillaBody = bipedBody;
    private final ModelRenderer vanillaRightArm = bipedRightArm;
    private final ModelRenderer vanillaLeftArm = bipedLeftArm;
    private final ModelRenderer vanillaRightLeg = bipedRightLeg;
    private final ModelRenderer vanillaLeftLeg = bipedLeftLeg;

    private final ModelRenderer modernHead;
    private final ModelRenderer modernHeadwear;
    private final ModelRenderer modernBody;
    private final ModelRenderer modernRightLeg;
    private final ModelRenderer wideRightArm;
    private final ModelRenderer wideLeftArm;
    private final ModelRenderer wideRightArmwear;
    private final ModelRenderer wideLeftArmwear;
    private final ModelRenderer slimRightArm;
    private final ModelRenderer slimLeftArm;
    private final ModelRenderer slimRightArmwear;
    private final ModelRenderer slimLeftArmwear;
    private final ModelRenderer modernLeftLeg;

    public ModelPlayer17(float scale) {
        super(scale);
        this.textureHeight = 64;

        this.modernHead = new ModelRenderer(this, 0, 0);
        this.modernHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale);
        this.modernHeadwear = new ModelRenderer(this, 32, 0);
        this.modernHeadwear.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale + 0.5F);
        this.modernBody = new ModelRenderer(this, 16, 16);
        this.modernBody.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, scale);
        this.modernRightLeg = new ModelRenderer(this, 0, 16);
        this.modernRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale);
        this.modernRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);

        this.wideRightArm = new ModelRenderer(this, 40, 16);
        this.wideRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, scale);
        this.wideRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);

        this.wideLeftArm = new ModelRenderer(this, 32, 48);
        this.wideLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, scale);
        this.wideLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);

        this.wideRightArmwear = new ModelRenderer(this, 40, 32);
        this.wideRightArmwear.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, scale + 0.25F);
        this.wideRightArmwear.setRotationPoint(-5.0F, 2.0F, 0.0F);

        this.wideLeftArmwear = new ModelRenderer(this, 48, 48);
        this.wideLeftArmwear.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, scale + 0.25F);
        this.wideLeftArmwear.setRotationPoint(5.0F, 2.0F, 0.0F);

        this.slimRightArm = new ModelRenderer(this, 40, 16);
        this.slimRightArm.addBox(-2.0F, -2.0F, -2.0F, 3, 12, 4, scale);
        this.slimRightArm.setRotationPoint(-5.0F, 2.5F, 0.0F);

        this.slimLeftArm = new ModelRenderer(this, 32, 48);
        this.slimLeftArm.addBox(-1.0F, -2.0F, -2.0F, 3, 12, 4, scale);
        this.slimLeftArm.setRotationPoint(5.0F, 2.5F, 0.0F);

        this.slimRightArmwear = new ModelRenderer(this, 40, 32);
        this.slimRightArmwear.addBox(-2.0F, -2.0F, -2.0F, 3, 12, 4, scale + 0.25F);
        this.slimRightArmwear.setRotationPoint(-5.0F, 2.5F, 0.0F);

        this.slimLeftArmwear = new ModelRenderer(this, 48, 48);
        this.slimLeftArmwear.addBox(-1.0F, -2.0F, -2.0F, 3, 12, 4, scale + 0.25F);
        this.slimLeftArmwear.setRotationPoint(5.0F, 2.5F, 0.0F);

        this.modernLeftLeg = new ModelRenderer(this, 16, 48);
        this.modernLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale);
        this.modernLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);

        this.bipedBodyWear = new ModelRenderer(this, 16, 32);
        this.bipedBodyWear.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, scale + 0.25F);
        this.bipedBodyWear.setRotationPoint(0.0F, 0.0F, 0.0F);

        this.bipedRightLegwear = new ModelRenderer(this, 0, 32);
        this.bipedRightLegwear.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale + 0.25F);
        this.bipedRightLegwear.setRotationPoint(-1.9F, 12.0F, 0.0F);

        this.bipedLeftLegwear = new ModelRenderer(this, 0, 48);
        this.bipedLeftLegwear.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale + 0.25F);
        this.bipedLeftLegwear.setRotationPoint(1.9F, 12.0F, 0.0F);

        applyModel(null);
    }

    void applyModel(SkinModel model) {
        boolean modern = model != null;
        boolean slim = model == SkinModel.SLIM;
        bipedHead = modern ? modernHead : vanillaHead;
        bipedHeadwear = modern ? modernHeadwear : vanillaHeadwear;
        bipedBody = modern ? modernBody : vanillaBody;
        bipedRightLeg = modern ? modernRightLeg : vanillaRightLeg;
        bipedLeftLeg = modern ? modernLeftLeg : vanillaLeftLeg;
        bipedRightArm = modern ? (slim ? slimRightArm : wideRightArm) : vanillaRightArm;
        bipedLeftArm = modern ? (slim ? slimLeftArm : wideLeftArm) : vanillaLeftArm;
        bipedRightArmwear = slim ? slimRightArmwear : wideRightArmwear;
        bipedLeftArmwear = slim ? slimLeftArmwear : wideLeftArmwear;
        bipedBodyWear.showModel = modern;
        bipedLeftArmwear.showModel = modern;
        bipedRightArmwear.showModel = modern;
        bipedLeftLegwear.showModel = modern;
        bipedRightLegwear.showModel = modern;
    }

    private static void copyAngles(ModelRenderer from, ModelRenderer to) {
        to.rotateAngleX = from.rotateAngleX;
        to.rotateAngleY = from.rotateAngleY;
        to.rotateAngleZ = from.rotateAngleZ;
        to.rotationPointX = from.rotationPointX;
        to.rotationPointY = from.rotationPointY;
        to.rotationPointZ = from.rotationPointZ;
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks,
                                  float netHeadYaw, float headPitch, float scale, Entity entity) {
        SkinModel model = null;
        if (entity instanceof AbstractClientPlayer && SkinsAndCapes.SERVICE != null) {
            GameProfile profile = ((AbstractClientPlayer) entity).getGameProfile();
            ResolvedSkin resolved = SkinsAndCapes.SERVICE.resolved(new GameIdentity(profile.getName(), profile.getId()));
            if (resolved != null && resolved.hasSkin()) {
                model = resolved.model();
            }
        }

        applyModel(model);
        super.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entity);

        copyAngles(this.bipedLeftLeg, this.bipedLeftLegwear);
        copyAngles(this.bipedRightLeg, this.bipedRightLegwear);
        copyAngles(this.bipedLeftArm, this.bipedLeftArmwear);
        copyAngles(this.bipedRightArm, this.bipedRightArmwear);
        copyAngles(this.bipedBody, this.bipedBodyWear);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                       float netHeadYaw, float headPitch, float scale) {
        super.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);

        GL11.glPushMatrix();
        if (this.isChild) {
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            GL11.glTranslatef(0.0F, 24.0F * scale, 0.0F);
        }
        this.bipedLeftLegwear.render(scale);
        this.bipedRightLegwear.render(scale);
        this.bipedLeftArmwear.render(scale);
        this.bipedRightArmwear.render(scale);
        this.bipedBodyWear.render(scale);
        GL11.glPopMatrix();
    }
}
