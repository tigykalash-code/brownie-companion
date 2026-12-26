package com.brownie.companion.client.model;

import com.brownie.companion.client.render.BrownieRenderState;
import com.brownie.companion.entity.BrownieEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.Map;

/** Minecraft-native 52-cuboid Brownie rig converted from the supplied OBJ. */
public final class BrownieModel extends EntityModel<BrownieRenderState> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            Identifier.fromNamespaceAndPath("brownie", "brownie"), "main");

    private static final int[][] MATERIAL_UV = {
            {0, 0}, {64, 0}, {128, 0}, {192, 0},
            {0, 64}, {64, 64}, {128, 64}, {192, 64},
            {0, 128}, {64, 128}, {128, 128}, {192, 128}
    };

    // Each cuboid receives its own non-overlapping UV island inside its material tile.
    private static final java.util.Map<String, int[]> PART_UV = java.util.Map.ofEntries(
            Map.entry("body_00", new int[]{0, 0}),
            Map.entry("shoulders_01", new int[]{34, 11}),
            Map.entry("chest_patch_02", new int[]{13, 0}),
            Map.entry("leg_03", new int[]{54, 0}),
            Map.entry("cream_sock_04", new int[]{0, 5}),
            Map.entry("hoof_05", new int[]{0, 0}),
            Map.entry("leg_06", new int[]{53, 11}),
            Map.entry("cream_sock_07", new int[]{24, 0}),
            Map.entry("hoof_08", new int[]{11, 0}),
            Map.entry("leg_09", new int[]{31, 22}),
            Map.entry("cream_sock_10", new int[]{34, 0}),
            Map.entry("hoof_11", new int[]{22, 0}),
            Map.entry("leg_12", new int[]{17, 24}),
            Map.entry("cream_sock_13", new int[]{44, 0}),
            Map.entry("hoof_14", new int[]{33, 0}),
            Map.entry("neck_15", new int[]{0, 17}),
            Map.entry("head_16", new int[]{34, 0}),
            Map.entry("muzzle_17", new int[]{17, 17}),
            Map.entry("muzzle_lighter_18", new int[]{0, 0}),
            Map.entry("left_ear_19", new int[]{0, 28}),
            Map.entry("right_ear_20", new int[]{8, 28}),
            Map.entry("left_ear_inner_21", new int[]{54, 0}),
            Map.entry("right_ear_inner_22", new int[]{58, 0}),
            Map.entry("eye_white_23", new int[]{0, 0}),
            Map.entry("amber_iris_24", new int[]{0, 0}),
            Map.entry("pupil_25", new int[]{0, 0}),
            Map.entry("eye_glint_26", new int[]{10, 0}),
            Map.entry("eye_white_27", new int[]{5, 0}),
            Map.entry("amber_iris_28", new int[]{4, 0}),
            Map.entry("pupil_29", new int[]{4, 0}),
            Map.entry("eye_glint_30", new int[]{13, 0}),
            Map.entry("mane_cap_31", new int[]{0, 0}),
            Map.entry("forelock_32", new int[]{29, 15}),
            Map.entry("forelock_highlight_33", new int[]{0, 8}),
            Map.entry("left_cheek_mane_34", new int[]{17, 10}),
            Map.entry("right_cheek_mane_35", new int[]{0, 18}),
            Map.entry("left_mane_tip_36", new int[]{30, 0}),
            Map.entry("right_mane_tip_37", new int[]{15, 7}),
            Map.entry("neck_mane_38", new int[]{40, 0}),
            Map.entry("neck_mane_lower_39", new int[]{15, 0}),
            Map.entry("tail_root_40", new int[]{23, 0}),
            Map.entry("tail_mid_41", new int[]{0, 9}),
            Map.entry("tail_tip_42", new int[]{0, 0}),
            Map.entry("tail_upper_lock_43", new int[]{40, 8}),
            Map.entry("ear_clip_44", new int[]{0, 0}),
            Map.entry("tree_mark_45", new int[]{7, 0}),
            Map.entry("tree_lower_46", new int[]{0, 0}),
            Map.entry("tree_middle_47", new int[]{0, 5}),
            Map.entry("tree_top_48", new int[]{12, 0}),
            Map.entry("tree_star_49", new int[]{0, 0}),
            Map.entry("red_baubles_50", new int[]{0, 0}),
            Map.entry("red_baubles_51", new int[]{4, 0})
    );

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart frontLeftLeg;
    private final ModelPart frontRightLeg;
    private final ModelPart backLeftLeg;
    private final ModelPart backRightLeg;
    private final ModelPart tail;

    public BrownieModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        this.frontLeftLeg = root.getChild("front_left_leg");
        this.frontRightLeg = root.getChild("front_right_leg");
        this.backLeftLeg = root.getChild("back_left_leg");
        this.backRightLeg = root.getChild("back_right_leg");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, -5.0F));
        PartDefinition mane = head.addOrReplaceChild("mane", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition tail = root.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offset(0.0F, 13.2F, 5.4F));
        PartDefinition backLeft = root.addOrReplaceChild("back_left_leg", CubeListBuilder.create(), PartPose.offset(-2.08F, 16.42F, 3.28F));
        PartDefinition frontLeft = root.addOrReplaceChild("front_left_leg", CubeListBuilder.create(), PartPose.offset(-2.08F, 16.42F, -3.52F));
        PartDefinition backRight = root.addOrReplaceChild("back_right_leg", CubeListBuilder.create(), PartPose.offset(2.08F, 16.42F, 3.28F));
        PartDefinition frontRight = root.addOrReplaceChild("front_right_leg", CubeListBuilder.create(), PartPose.offset(2.08F, 16.42F, -3.52F));

        addCube(body, "body_00", 0, -3.100F, 12.500F, -4.500F, 6.200F, 5.000F, 9.400F);
        addCube(body, "shoulders_01", 0, -2.500F, 11.100F, -5.380F, 5.000F, 5.400F, 3.400F);
        addCube(body, "chest_patch_02", 1, -1.840F, 13.640F, -4.240F, 3.680F, 3.280F, 0.720F);

        addCube(backLeft, "leg_03", 0, -0.840F, 0.0F, -0.960F, 1.680F, 6.200F, 1.920F);
        addCube(backLeft, "cream_sock_04", 1, -0.880F, 4.260F, -1.000F, 1.760F, 1.680F, 2.000F);
        addCube(backLeft, "hoof_05", 4, -0.960F, 5.860F, -1.080F, 1.920F, 1.440F, 2.160F);
        addCube(frontLeft, "leg_06", 0, -0.840F, 0.0F, -0.960F, 1.680F, 6.200F, 1.920F);
        addCube(frontLeft, "cream_sock_07", 1, -0.880F, 4.260F, -1.000F, 1.760F, 1.680F, 2.000F);
        addCube(frontLeft, "hoof_08", 4, -0.960F, 5.860F, -1.080F, 1.920F, 1.440F, 2.160F);
        addCube(backRight, "leg_09", 0, -0.840F, 0.0F, -0.960F, 1.680F, 6.200F, 1.920F);
        addCube(backRight, "cream_sock_10", 1, -0.880F, 4.260F, -1.000F, 1.760F, 1.680F, 2.000F);
        addCube(backRight, "hoof_11", 4, -0.960F, 5.860F, -1.080F, 1.920F, 1.440F, 2.160F);
        addCube(frontRight, "leg_12", 0, -0.840F, 0.0F, -0.960F, 1.680F, 6.200F, 1.920F);
        addCube(frontRight, "cream_sock_13", 1, -0.880F, 4.260F, -1.000F, 1.760F, 1.680F, 2.000F);
        addCube(frontRight, "hoof_14", 4, -0.960F, 5.860F, -1.080F, 1.920F, 1.440F, 2.160F);

        addCube(head, "neck_15", 0, -1.840F, -2.700F, -1.180F, 3.680F, 5.000F, 3.400F);
        addCube(head, "head_16", 0, -2.360F, -4.900F, -3.580F, 4.720F, 4.600F, 4.200F);
        addCube(head, "muzzle_17", 0, -1.640F, -2.500F, -4.920F, 3.280F, 2.200F, 2.400F);
        addCube(head, "muzzle_lighter_18", 1, -1.560F, -0.720F, -4.760F, 3.120F, 0.640F, 1.920F);
        addCube(head, "left_ear_19", 0, -2.200F, -7.440F, -1.960F, 1.360F, 3.280F, 1.520F);
        addCube(head, "right_ear_20", 0, 0.840F, -7.440F, -1.960F, 1.360F, 3.280F, 1.520F);
        addCube(head, "left_ear_inner_21", 1, -1.880F, -6.800F, -2.160F, 0.720F, 1.840F, 0.240F);
        addCube(head, "right_ear_inner_22", 1, 1.160F, -6.800F, -2.160F, 0.720F, 1.840F, 0.240F);
        addCube(head, "eye_white_23", 5, -1.900F, -3.680F, -3.812F, 1.080F, 1.600F, 0.400F);
        addCube(head, "amber_iris_24", 6, -1.700F, -3.340F, -4.000F, 0.680F, 1.080F, 0.280F);
        addCube(head, "pupil_25", 7, -1.540F, -3.120F, -4.130F, 0.360F, 0.720F, 0.180F);
        addCube(head, "eye_glint_26", 5, -1.600F, -3.280F, -4.210F, 0.200F, 0.240F, 0.100F);
        addCube(head, "eye_white_27", 5, 0.820F, -3.680F, -3.812F, 1.080F, 1.600F, 0.400F);
        addCube(head, "amber_iris_28", 6, 1.020F, -3.340F, -4.000F, 0.680F, 1.080F, 0.280F);
        addCube(head, "pupil_29", 7, 1.180F, -3.120F, -4.130F, 0.360F, 0.720F, 0.180F);
        addCube(head, "eye_glint_30", 5, 1.120F, -3.280F, -4.210F, 0.200F, 0.240F, 0.100F);

        addCube(mane, "mane_cap_31", 2, -2.700F, -5.760F, -3.120F, 5.400F, 2.080F, 4.800F);
        addCube(mane, "forelock_32", 2, -2.240F, -5.160F, -4.000F, 2.880F, 1.920F, 2.000F);
        addCube(mane, "forelock_highlight_33", 3, -0.040F, -4.880F, -3.960F, 2.320F, 1.600F, 1.680F);
        addCube(mane, "left_cheek_mane_34", 2, -3.320F, -4.700F, -2.900F, 1.360F, 3.800F, 3.400F);
        addCube(mane, "right_cheek_mane_35", 2, 1.960F, -4.700F, -2.900F, 1.360F, 3.800F, 3.400F);
        addCube(mane, "left_mane_tip_36", 3, -3.480F, -2.520F, -1.640F, 1.200F, 2.800F, 2.880F);
        addCube(mane, "right_mane_tip_37", 3, 2.280F, -2.520F, -1.640F, 1.200F, 2.800F, 2.880F);
        addCube(mane, "neck_mane_38", 2, -2.400F, -4.500F, 0.180F, 4.800F, 3.800F, 2.200F);
        addCube(mane, "neck_mane_lower_39", 3, -2.000F, -2.300F, 0.680F, 4.000F, 2.600F, 2.400F);

        addCube(tail, "tail_root_40", 2, -1.360F, -1.500F, -2.200F, 2.720F, 3.000F, 4.400F);
        addCube(tail, "tail_mid_41", 2, -1.720F, -0.640F, 1.000F, 3.440F, 2.880F, 3.600F);
        addCube(tail, "tail_tip_42", 3, -1.520F, 0.360F, 3.680F, 3.680F, 2.480F, 2.800F);
        addCube(tail, "tail_upper_lock_43", 2, -2.000F, -0.840F, 3.100F, 3.040F, 1.520F, 3.000F);
        addCube(head, "ear_clip_44", 8, 1.960F, -6.000F, -2.160F, 0.880F, 1.120F, 0.720F);

        addCube(body, "tree_mark_45", 9, -3.300F, 12.840F, 2.000F, 0.240F, 1.920F, 1.200F);
        addCube(body, "tree_lower_46", 9, -3.460F, 12.240F, 1.500F, 0.240F, 0.720F, 2.200F);
        addCube(body, "tree_middle_47", 9, -3.460F, 11.560F, 1.760F, 0.240F, 0.720F, 1.680F);
        addCube(body, "tree_top_48", 9, -3.460F, 10.960F, 2.040F, 0.240F, 0.640F, 1.120F);
        addCube(body, "tree_star_49", 11, -3.640F, 10.440F, 2.320F, 0.240F, 0.480F, 0.560F);
        addCube(body, "red_baubles_50", 10, -3.640F, 12.220F, 3.180F, 0.240F, 0.360F, 0.360F);
        addCube(body, "red_baubles_51", 10, -3.640F, 11.660F, 2.140F, 0.240F, 0.360F, 0.360F);

        return LayerDefinition.create(mesh, 256, 256);
    }

    private static void addCube(PartDefinition parent, String name, int material,
                                float x, float y, float z, float width, float height, float depth) {
        int[] tile = MATERIAL_UV[material];
        int[] offset = PART_UV.get(name);
        if (offset == null) {
            throw new IllegalStateException("Missing texture UV island for Brownie part: " + name);
        }
        parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(tile[0] + offset[0], tile[1] + offset[1])
                        .addBox(x, y, z, width, height, depth),
                PartPose.ZERO);
    }

    @Override
    public void setupAnim(BrownieRenderState state) {
        super.setupAnim(state);
        float walk = state.walkAnimationSpeed;
        float phase = state.walkAnimationPos * 0.6662F;
        float swing = Mth.cos(phase) * 1.35F * walk;
        float idle = state.ageInTicks;

        this.body.y = 0.0F;
        this.body.xRot = 0.0F;
        this.frontLeftLeg.xRot = swing;
        this.backRightLeg.xRot = swing;
        this.frontRightLeg.xRot = -swing;
        this.backLeftLeg.xRot = -swing;

        this.head.xRot = state.xRot * ((float) Math.PI / 180.0F)
                + Mth.sin(idle * 0.055F) * 0.025F;
        this.head.yRot = state.yRot * ((float) Math.PI / 180.0F);
        this.head.zRot = 0.0F;
        this.tail.yRot = Mth.sin(idle * 0.09F) * 0.12F;
        this.tail.xRot = Mth.cos(idle * 0.07F) * 0.06F;

        // Each personality state has its own gentle idle pose.
        switch (state.mood) {
            case BrownieEntity.MOOD_CURIOUS -> {
                this.head.yRot += Mth.sin(idle * 0.10F) * 0.10F;
                this.head.zRot = 0.13F + Mth.sin(idle * 0.08F) * 0.025F;
                this.tail.yRot *= 0.7F;
            }
            case BrownieEntity.MOOD_HAPPY -> {
                this.head.xRot -= 0.12F + Mth.sin(idle * 0.16F) * 0.035F;
                this.tail.yRot += Mth.sin(idle * 0.18F) * 0.16F;
                this.tail.xRot -= 0.08F;
            }
            case BrownieEntity.MOOD_SLEEPY -> {
                this.head.xRot += 0.36F + Mth.sin(idle * 0.045F) * 0.025F;
                this.frontLeftLeg.xRot = 0.22F;
                this.frontRightLeg.xRot = 0.22F;
                this.backLeftLeg.xRot = -0.08F;
                this.backRightLeg.xRot = -0.08F;
                this.body.y = 0.035F + Mth.sin(idle * 0.04F) * 0.018F;
                this.tail.yRot = Mth.sin(idle * 0.035F) * 0.035F;
                this.tail.xRot += 0.045F;
            }
            default -> {
                // Calm: use the soft default breathing and tail-sway animation.
            }
        }

        if (state.playful) {
            float bounce = Mth.sin(idle * 0.42F);
            this.body.y = -0.10F + Math.max(0.0F, bounce) * 0.08F;
            this.head.xRot -= 0.16F + bounce * 0.055F;
            this.tail.yRot += Mth.sin(idle * 0.52F) * 0.22F;
            this.tail.xRot -= 0.08F;
            this.frontLeftLeg.xRot = -0.24F + bounce * 0.10F;
            this.frontRightLeg.xRot = -0.24F - bounce * 0.10F;
        }

        switch (state.trick) {
            case BrownieEntity.TRICK_BOW -> {
                this.head.xRot += 0.48F + Mth.sin(idle * 0.18F) * 0.025F;
                this.body.y = 0.025F;
                this.frontLeftLeg.xRot = 0.12F;
                this.frontRightLeg.xRot = 0.12F;
                this.tail.yRot *= 0.35F;
            }
            case BrownieEntity.TRICK_TWIRL -> {
                float turn = Mth.sin(idle * 0.36F);
                this.head.yRot += turn * 0.62F;
                this.head.zRot = turn * 0.12F;
                this.tail.yRot += turn * 0.42F;
                this.frontLeftLeg.xRot = -0.18F + turn * 0.10F;
                this.backRightLeg.xRot = 0.16F - turn * 0.08F;
            }
            case BrownieEntity.TRICK_HOP -> {
                float hop = Math.abs(Mth.sin(idle * 0.34F));
                this.body.y = -0.12F - hop * 0.12F;
                this.head.xRot -= 0.12F + hop * 0.08F;
                this.frontLeftLeg.xRot = -0.34F + hop * 0.10F;
                this.frontRightLeg.xRot = -0.34F - hop * 0.10F;
                this.backLeftLeg.xRot = 0.14F;
                this.backRightLeg.xRot = 0.14F;
                this.tail.xRot -= 0.10F;
            }
            case BrownieEntity.TRICK_NOD -> {
                float nod = Mth.sin(idle * 0.42F);
                this.head.xRot += 0.10F + Math.max(0.0F, nod) * 0.38F;
                this.head.zRot += Mth.sin(idle * 0.21F) * 0.035F;
                this.tail.yRot += nod * 0.12F;
                this.frontLeftLeg.xRot = 0.04F;
                this.frontRightLeg.xRot = 0.04F;
            }
            default -> {
                // No trick is currently being performed.
            }
        }

        if (state.dayResting && !state.grooming) {
            float breathing = Mth.sin(idle * 0.055F);
            this.body.y = 0.045F + breathing * 0.014F;
            this.body.xRot = 0.025F;
            this.head.xRot += 0.34F + breathing * 0.018F;
            this.tail.xRot += 0.075F;
            this.tail.yRot *= 0.30F;
            this.frontLeftLeg.xRot = 0.10F;
            this.frontRightLeg.xRot = 0.10F;
            this.backLeftLeg.xRot = -0.06F;
            this.backRightLeg.xRot = -0.06F;
        }

        if (state.sheltering && !state.grooming && !state.dayResting) {
            this.body.y = 0.025F + Mth.sin(idle * 0.045F) * 0.012F;
            this.head.xRot += 0.18F + Mth.sin(idle * 0.06F) * 0.018F;
            this.tail.yRot *= 0.45F;
            this.tail.xRot += 0.045F;
        }

        if (state.grooming) {
            float relaxedMotion = Mth.sin(idle * 0.28F);
            this.body.y = 0.025F + Mth.sin(idle * 0.18F) * 0.012F;
            this.head.xRot += 0.28F + relaxedMotion * 0.025F;
            this.head.zRot = Mth.sin(idle * 0.22F) * 0.025F;
            this.tail.xRot += 0.05F;
            this.tail.yRot += Mth.sin(idle * 0.24F) * 0.08F;
            this.frontLeftLeg.xRot = 0.035F;
            this.frontRightLeg.xRot = 0.035F;
            this.backLeftLeg.xRot = -0.025F;
            this.backRightLeg.xRot = -0.025F;
        }

        // Weather-specific body language: Brownie tucks in during rain and
        // becomes visibly more alert when thunder rolls nearby.
        if (state.weatherReaction == 1 && !state.grooming) {
            this.head.xRot += 0.12F + Mth.sin(idle * 0.12F) * 0.025F;
            this.tail.xRot += 0.08F;
            this.tail.yRot *= 0.55F;
        } else if (state.weatherReaction == BrownieEntity.WEATHER_SNOW && !state.grooming) {
            float snowGaze = Mth.sin(idle * 0.10F);
            this.head.xRot -= 0.08F + Math.max(0.0F, snowGaze) * 0.035F;
            this.head.yRot += Mth.sin(idle * 0.07F) * 0.06F;
            this.body.y = 0.018F + Mth.sin(idle * 0.08F) * 0.012F;
            this.tail.xRot += 0.035F;
        } else if (state.weatherReaction == 2 && !state.grooming) {
            float startled = Mth.sin(idle * 0.32F);
            this.head.xRot -= 0.08F + Math.max(0.0F, startled) * 0.04F;
            this.head.zRot += Mth.sin(idle * 0.22F) * 0.035F;
            this.tail.xRot += 0.14F;
            this.tail.yRot += Mth.sin(idle * 0.16F) * 0.045F;
        }
    }
}
