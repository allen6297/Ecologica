package com.allen6297.ecologica.datagen;

import java.util.Optional;

import org.jspecify.annotations.NonNull;

import com.allen6297.ecologica.Ecologica;
import com.allen6297.ecologica.registry.EcologicaBlocks;
import com.allen6297.ecologica.registry.EcologicaItems;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.ConditionBuilder;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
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
        groundLichen(blockModels, EcologicaBlocks.SPROUTED_GLOW_LICHEN.get(),
                "ecologica:block/sprouted_glow_lichen_fan",
                "ecologica:block/sprouted_glow_lichen_mat",
                "ecologica:block/sprouted_glow_lichen");
        groundLichen(blockModels, EcologicaBlocks.SHEARED_GLOW_LICHEN.get(),
                "ecologica:block/sheared_glow_lichen",
                "ecologica:block/sheared_glow_lichen",
                "ecologica:block/sheared_glow_lichen");
        carpet(blockModels, EcologicaBlocks.TUNDRA_MOSS.get());
        cross(blockModels, EcologicaBlocks.ORANGE_STUNTED_SHRUB.get());
        cross(blockModels, EcologicaBlocks.YELLOW_STUNTED_SHRUB.get());
        itemModels.generateFlatItem(EcologicaItems.RAW_BOG_IRON.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(EcologicaItems.PHOSPHORUS.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(EcologicaItems.QIVIUT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(EcologicaItems.MUSKOX_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);
    }

    /**
     * Klei Wright's ground lichen, one copy per face. The model is authored on the floor,
     * which is this block's down face. The other faces are that same model turned onto the wall or ceiling.
     * Pack wall models reference a texture named "missing", so they are not used.
     */
    private static void groundLichen(BlockModelGenerators blockModels, Block block, String fan, String mat, String particle) {
        Identifier model = Identifier.fromNamespaceAndPath(Ecologica.MOD_ID, "block/" + builtInName(block));
        blockModels.modelOutput.accept(model, () -> groundLichenModel(fan, mat, particle));
        MultiVariant grounded = new MultiVariant(WeightedList.of(new Variant(model)));
        ConditionBuilder bare = new ConditionBuilder();
        for (Direction direction : Direction.values()) {
            bare.term(MultifaceBlock.getFaceProperty(direction), false);
        }
        var noFaces = bare.build();
        MultiPartGenerator parts = MultiPartGenerator.multiPart(block);
        for (Direction direction : Direction.values()) {
            MultiVariant turned = grounded.with(groundFaceRotation(direction));
            parts.with(new ConditionBuilder().term(MultifaceBlock.getFaceProperty(direction), true), turned);
            parts.with(noFaces, turned);
        }
        blockModels.blockStateOutput.accept(parts);
    }

    private static String builtInName(Block block) {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    /**
     * The ground model sits on the down face. These turns move that face onto each side.
     * Blockstate rotation applies x first, then y.
     */
    private static VariantMutator groundFaceRotation(Direction direction) {
        VariantMutator uvLock = VariantMutator.UV_LOCK.withValue(true);
        return switch (direction) {
            case DOWN -> variant -> variant;
            case UP -> VariantMutator.X_ROT.withValue(Quadrant.R180).then(uvLock);
            case NORTH -> VariantMutator.X_ROT.withValue(Quadrant.R270).then(uvLock);
            case EAST -> VariantMutator.X_ROT.withValue(Quadrant.R270)
                    .then(VariantMutator.Y_ROT.withValue(Quadrant.R90))
                    .then(uvLock);
            case SOUTH -> VariantMutator.X_ROT.withValue(Quadrant.R270)
                    .then(VariantMutator.Y_ROT.withValue(Quadrant.R180))
                    .then(uvLock);
            case WEST -> VariantMutator.X_ROT.withValue(Quadrant.R270)
                    .then(VariantMutator.Y_ROT.withValue(Quadrant.R270))
                    .then(uvLock);
        };
    }

    private static JsonObject groundLichenModel(String fanTexture, String matTexture, String particle) {
        JsonObject root = new JsonObject();
        JsonObject textures = new JsonObject();
        textures.addProperty("fan", fanTexture);
        textures.addProperty("texture", matTexture);
        textures.addProperty("particle", particle);
        root.add("textures", textures);
        JsonArray elements = new JsonArray();
        elements.add(fan(8, 0, 0, 24, 0, 16, "z", 8, 0, 0, 22.5, 90, 270, false));
        elements.add(fan(-8, 0, 0, 8, 0, 16, "z", 8, 0, 0, -22.5, 270, 90, false));
        elements.add(fan(0, 0, 8, 16, 0, 24, "x", 0, 0, 8, -22.5, 0, 0, true));
        elements.add(fan(0, 0, -8, 16, 0, 8, "x", 0, 0, 8, 22.5, 0, 0, false));
        JsonObject mat = new JsonObject();
        mat.add("from", nums(0, 0.25, 0));
        mat.add("to", nums(16, 0.25, 16));
        JsonObject faces = new JsonObject();
        faces.add("down", uvFace(0, 16, 16, 0, "#texture", 0));
        faces.add("up", uvFace(0, 0, 16, 16, "#texture", 0));
        mat.add("faces", faces);
        elements.add(mat);
        root.add("elements", elements);
        return root;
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

    private static void cross(BlockModelGenerators blockModels, Block block) {
        Identifier model = CROSS.create(
                block,
                new TextureMapping().put(TextureSlot.CROSS, TextureMapping.getBlockTexture(block)),
                blockModels.modelOutput);
        blockModels.blockStateOutput.accept(
                BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(model)));
    }
}
