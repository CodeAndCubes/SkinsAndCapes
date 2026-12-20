package com.codeandcubes.mc1710;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.codeandcubes.core.skin.SkinModel;
import java.lang.reflect.Field;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.PositionTextureVertex;
import net.minecraft.client.model.TexturedQuad;
import org.junit.jupiter.api.Test;

class ModelPlayer17Test {

    @Test
    void capeUsesFullHeightOfBothFaces() throws Exception {
        assertCape(new ModelPlayer17(0));
    }

    @Test
    void vanillaSkinUsesTwoToOneLayout() {
        ModelPlayer17 player = new ModelPlayer17(0);
        assertSkinHeight(player, 32);
    }

    @Test
    void switchingPlayersKeepsCapeIndependentOfSkinAndArmWidth() throws Exception {
        ModelPlayer17 player = new ModelPlayer17(0);
        for (SkinModel model : new SkinModel[] {SkinModel.SLIM, SkinModel.WIDE, null, SkinModel.SLIM}) {
            player.applyModel(model);
            assertCape(player);
            assertSkinHeight(player, model == null ? 32 : 64);
            assertEquals(model != null, player.bipedBodyWear.showModel);
            for (ModelRenderer arm : new ModelRenderer[] {player.bipedLeftArm, player.bipedRightArm}) {
                ModelBox box = (ModelBox) arm.cubeList.get(0);
                assertEquals(model == SkinModel.SLIM ? 3 : 4, box.posX2 - box.posX1);
            }
        }
    }

    private static void assertSkinHeight(ModelPlayer17 player, int height) {
        for (ModelRenderer part : new ModelRenderer[] {player.bipedHead, player.bipedHeadwear,
                player.bipedBody, player.bipedRightArm, player.bipedLeftArm, player.bipedLeftLeg,
                player.bipedRightLeg}) {
            assertEquals(64, part.textureWidth);
            assertEquals(height, part.textureHeight);
        }
    }

    private static void assertCape(ModelPlayer17 player) throws Exception {
        ModelRenderer cape = player.bipedCloak;
        assertEquals(1, cape.cubeList.size());
        Field faces = ModelBox.class.getDeclaredField("quadList");
        faces.setAccessible(true);
        TexturedQuad[] quads = (TexturedQuad[]) faces.get(cape.cubeList.get(0));
        for (int face : new int[] {4, 5}) {
            float top = 1, bottom = 0;
            for (PositionTextureVertex vertex : quads[face].vertexPositions) {
                top = Math.min(top, vertex.texturePositionY);
                bottom = Math.max(bottom, vertex.texturePositionY);
            }
            assertEquals(1 / 32F, top);
            assertEquals(17 / 32F, bottom);
        }
    }
}
