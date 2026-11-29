package com.allen6297.ecologica.datagen;

import java.util.Optional;

import org.jspecify.annotations.NonNull;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import com.allen6297.ecologica.Ecologica;
import com.allen6297.ecologica.registry.EcologicaBlocks;
import com.allen6297.ecologica.registry.EcologicaItems;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.ConditionBuilder;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MultifaceBlock;

import com.mojang.math.Quadrant;

public class EcologicaModelProvider extends ModelProvider {
    private static final ModelTemplate CROSS = new ModelTemplate(
            Optional.of(Identifier.fromNamespaceAndPath("minecraft", "block/cross")),
            Optional.empty(),
            TextureSlot.CROSS);
    private static final ModelTemplate CARPET = new ModelTemplate(
            Optional.of(Identifier.fromNamespaceAndPath("minecraft", "block/carpet")),
            Optional.empty(),
            TextureSlot.WOOL);

    public EcologicaModelProvider(PackOutput output) {
        super(output, Ecologica.MOD_ID);
    }

    @Override
    protected void registerModels(@NonNull BlockModelGenerators blockModels, @NonNull ItemModelGenerators itemModels) {
        blockModels.createTrivialCube(EcologicaBlocks.BOG_IRON_ORE.get());
        blockModels.createTrivialCube(EcologicaBlocks.PEAT.get());
        blockModels.createTrivialCube(EcologicaBlocks.DRIED_FEN_SOIL.get());
        carpet(blockModels, EcologicaBlocks.FEN_MOSS.get());
        blockModels.createTrivialCube(EcologicaBlocks.SMOOTH_BASALT_IRON_ORE.get());
        sproutedLichen(blockModels);
        lichen(blockModels, EcologicaBlocks.SHEARED_GLOW_LICHEN.get());
        carpet(blockModels, EcologicaBlocks.TUNDRA_MOSS.get());
        cross(blockModels, EcologicaBlocks.ORANGE_STUNTED_SHRUB.get());
        cross(blockModels, EcologicaBlocks.YELLOW_STUNTED_SHRUB.get());
        itemModels.generateFlatItem(EcologicaItems.RAW_BOG_IRON.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(EcologicaItems.PHOSPHORUS.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(EcologicaItems.QIVIUT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(EcologicaItems.MUSKOX_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);
    }

    /**
     * Klei Wright's ground lichen on the down face (weighted mat/fan variants), and a flat
     * sheet on walls and ceilings so spread still reads. Texture paths are in this mod's namespace.
     */
    private static void sproutedLichen(BlockModelGenerators blockModels) {
        Block block = EcologicaBlocks.SPROUTED_GLOW_LICHEN.get();
        Identifier ground = blockModel("sprouted_glow_lichen");
        Identifier ground1 = blockModel("sprouted_glow_lichen_1");
        Identifier ground2 = blockModel("sprouted_glow_lichen_2");
        Identifier ground3 = blockModel("sprouted_glow_lichen_3");
        Identifier ground4 = blockModel("sprouted_glow_lichen_4");
        Identifier face = blockModel("sprouted_glow_lichen_face");

        blockModels.modelOutput.accept(ground, () -> groundLichenModel(0));
        blockModels.modelOutput.accept(ground1, () -> groundLichenModel(1));
        blockModels.modelOutput.accept(ground2, () -> groundLichenModel(2));
        blockModels.modelOutput.accept(ground3, () -> groundLichenModel(3));
        blockModels.modelOutput.accept(ground4, EcologicaModelProvider::groundLichenMatOnly);
        blockModels.modelOutput.accept(face, () -> lichenModel("ecologica:block/sprouted_glow_lichen"));

        MultiVariant grounds = new MultiVariant(WeightedList.<Variant>builder()
                .add(new Variant(ground), 2)
                .add(new Variant(ground1), 2)
                .add(new Variant(ground2), 2)
                .add(new Variant(ground3), 1)
                .add(new Variant(ground4), 1)
                .build());
        MultiVariant sheet = new MultiVariant(WeightedList.of(new Variant(face)));

        ConditionBuilder bare = new ConditionBuilder();
        for (Direction direction : Direction.values()) {
            bare.term(MultifaceBlock.getFaceProperty(direction), false);
        }
        var noFaces = bare.build();

        MultiPartGenerator parts = MultiPartGenerator.multiPart(block);
        parts.with(new ConditionBuilder().term(MultifaceBlock.getFaceProperty(Direction.DOWN), true), grounds);
        parts.with(noFaces, grounds);
        for (Direction direction : Direction.values()) {
            if (direction == Direction.DOWN) {
                continue;
            }
            MultiVariant turned = sheet.with(faceRotation(direction));
            parts.with(new ConditionBuilder().term(MultifaceBlock.getFaceProperty(direction), true), turned);
        }
        blockModels.blockStateOutput.accept(parts);
    }

    private static Identifier blockModel(String path) {
        return Identifier.fromNamespaceAndPath(Ecologica.MOD_ID, "block/" + path);
    }

    private static JsonObject groundLichenModel(int variant) {
        String suffix = variant == 0 ? "" : "_" + variant;
        JsonObject root = new JsonObject();
        JsonObject textures = new JsonObject();
        textures.addProperty("fan", "ecologica:block/sprouted_glow_lichen_fan" + suffix);
        textures.addProperty("texture", "ecologica:block/sprouted_glow_lichen_mat" + suffix);
        textures.addProperty("particle", "ecologica:block/sprouted_glow_lichen");
        root.add("textures", textures);
        JsonArray elements = new JsonArray();
        elements.add(fan(8, 0, 0, 24, 0, 16, "z", 8, 0, 0, 22.5, 90, 270, false));
        elements.add(fan(-8, 0, 0, 8, 0, 16, "z", 8, 0, 0, -22.5, 270, 90, false));
        elements.add(fan(0, 0, 8, 16, 0, 24, "x", 0, 0, 8, -22.5, 0, 0, true));
        elements.add(fan(0, 0, -8, 16, 0, 8, "x", 0, 0, 8, 22.5, 0, 0, false));
        elements.add(mat());
        root.add("elements", elements);
        return root;
    }

    /** Sparse mat-only ground variant from the pack (no fans). */
    private static JsonObject groundLichenMatOnly() {
        JsonObject root = new JsonObject();
        JsonObject textures = new JsonObject();
        textures.addProperty("texture", "ecologica:block/sprouted_glow_lichen_mat_4");
        textures.addProperty("particle", "ecologica:block/sprouted_glow_lichen");
        root.add("textures", textures);
        JsonArray elements = new JsonArray();
        elements.add(mat());
        root.add("elements", elements);
        return root;
    }

    private static JsonObject mat() {
        JsonObject mat = new JsonObject();
        mat.add("from", nums(0, 0.25, 0));
        mat.add("to", nums(16, 0.25, 16));
        JsonObject faces = new JsonObject();
        faces.add("down", uvFace(0, 16, 16, 0, "#texture", 0));
        faces.add("up", uvFace(0, 0, 16, 16, "#texture", 0));
        mat.add("faces", faces);
        return mat;
    }

    private static JsonObject fan(double x1, double y1, double z1, double x2, double y2, double z2,
            String axis, double ox, double oy, double oz, double angle, int upRot, int downRot, boolean flipped) {
        JsonObject element = new JsonObject();
        element.add("from", nums(x1, y1, z1));
        element.add("to", nums(x2, y2, z2));
        JsonObject rotation = new JsonObject();
        rotation.add("origin", nums(ox, oy, oz));
        rotation.addProperty("axis", axis);
        rotation.addProperty("angle", angle);
        rotation.addProperty("rescale", false);
        element.add("rotation", rotation);
        element.addProperty("shade_direction_override", "up");
        JsonObject faces = new JsonObject();
        faces.add("up", flipped ? uvFace(16, 16, 0, 0, "#fan", upRot) : uvFace(0, 0, 16, 16, "#fan", upRot));
        faces.add("down", flipped ? uvFace(16, 0, 0, 16, "#fan", downRot) : uvFace(0, 16, 16, 0, "#fan", downRot));
        element.add("faces", faces);
        return element;
    }

    private static JsonObject uvFace(int u1, int v1, int u2, int v2, String texture, int rotation) {
        JsonObject face = new JsonObject();
        JsonArray uv = new JsonArray();
        uv.add(u1);
        uv.add(v1);
        uv.add(u2);
        uv.add(v2);
        face.add("uv", uv);
        face.addProperty("texture", texture);
        if (rotation != 0) {
            face.addProperty("rotation", rotation);
        }
        return face;
    }

    private static JsonArray nums(double x, double y, double z) {
        JsonArray array = new JsonArray();
        array.add(x);
        array.add(y);
        array.add(z);
        return array;
    }

    private static void carpet(BlockModelGenerators blockModels, Block block) {
        Identifier model = CARPET.create(
                block,
                new TextureMapping().put(TextureSlot.WOOL, TextureMapping.getBlockTexture(block)),
                blockModels.modelOutput);
        blockModels.blockStateOutput.accept(
                BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(model)));
    }

    /** A north-facing sheet, rotated per face the same way vanilla glow lichen is. */
    private static void lichen(BlockModelGenerators blockModels, Block block) {
        Identifier model = ModelLocationUtils.getModelLocation(block);
        String texture = TextureMapping.getBlockTexture(block).sprite().toString();
        blockModels.modelOutput.accept(model, () -> lichenModel(texture));
        MultiVariant sheet = new MultiVariant(WeightedList.of(new Variant(model)));
        ConditionBuilder bare = new ConditionBuilder();
        for (Direction direction : Direction.values()) {
            bare.term(MultifaceBlock.getFaceProperty(direction), false);
        }
        var noFaces = bare.build();
        MultiPartGenerator parts = MultiPartGenerator.multiPart(block);
        for (Direction direction : Direction.values()) {
            MultiVariant turned = sheet.with(faceRotation(direction));
            parts.with(new ConditionBuilder().term(MultifaceBlock.getFaceProperty(direction), true), turned);
            parts.with(noFaces, turned);
        }
        blockModels.blockStateOutput.accept(parts);
    }

    private static VariantMutator faceRotation(Direction direction) {
        return switch (direction) {
            case EAST -> VariantMutator.Y_ROT.withValue(Quadrant.R90).then(VariantMutator.UV_LOCK.withValue(true));
            case SOUTH -> VariantMutator.Y_ROT.withValue(Quadrant.R180).then(VariantMutator.UV_LOCK.withValue(true));
            case WEST -> VariantMutator.Y_ROT.withValue(Quadrant.R270).then(VariantMutator.UV_LOCK.withValue(true));
            case UP -> VariantMutator.X_ROT.withValue(Quadrant.R270).then(VariantMutator.UV_LOCK.withValue(true));
            case DOWN -> VariantMutator.X_ROT.withValue(Quadrant.R90).then(VariantMutator.UV_LOCK.withValue(true));
            case NORTH -> variant -> variant;
        };
    }

    private static JsonObject lichenModel(String texture) {
        JsonObject root = new JsonObject();
        root.addProperty("ambientocclusion", false);
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", texture);
        textures.addProperty("lichen", texture);
        root.add("textures", textures);
        JsonObject element = new JsonObject();
        element.add("from", numbers(0, 0, 0.1));
        element.add("to", numbers(16, 16, 0.1));
        JsonObject faces = new JsonObject();
        faces.add("north", face(16, 0, 0, 16));
        faces.add("south", face(0, 0, 16, 16));
        element.add("faces", faces);
        JsonArray elements = new JsonArray();
        elements.add(element);
        root.add("elements", elements);
        return root;
    }

    private static JsonArray numbers(double x, double y, double z) {
        JsonArray array = new JsonArray();
        array.add(x);
        array.add(y);
        array.add(z);
        return array;
    }

    private static JsonObject face(int u1, int v1, int u2, int v2) {
        JsonObject face = new JsonObject();
        JsonArray uv = new JsonArray();
        uv.add(u1);
        uv.add(v1);
        uv.add(u2);
        uv.add(v2);
        face.add("uv", uv);
        face.addProperty("texture", "#lichen");
        return face;
    }

    private static void cross(BlockModelGenerators blockModels, Block block) {
        Identifier model = CROSS.create(
                block,
                new TextureMapping().put(TextureSlot.CROSS, TextureMapping.getBlockTexture(block)),
                blockModels.modelOutput);
        blockModels.blockStateOutput.accept(
                BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(model)));
    }
}
