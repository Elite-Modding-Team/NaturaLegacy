package com.progwml6.natura.nether.block.obelisk;

import java.util.Locale;
import java.util.Random;

import javax.annotation.Nullable;

import com.progwml6.natura.Natura;
import com.progwml6.natura.common.config.Config;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import slimeknights.mantle.block.EnumBlock;

public class BlockRespawnObelisk extends EnumBlock<BlockRespawnObelisk.ObeliskType> {
    public static PropertyEnum<ObeliskType> TYPE = PropertyEnum.create("type", ObeliskType.class);

    public BlockRespawnObelisk() {
        super(Material.WOOD, TYPE, ObeliskType.class);

        this.setCreativeTab(Natura.TAB);
        this.setHardness(2.0f);
        this.setResistance(10000.0F);
        this.setSoundType(SoundType.GLASS);
    }

    @Override
    public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> list) {
        for (ObeliskType type : ObeliskType.values()) {
            if (type == ObeliskType.ACTIVE) {
                continue;
            }
            list.add(new ItemStack(this, 1, type.getMeta()));
        }
    }

    @Override
    public BlockPos getBedSpawnPosition(IBlockState state, IBlockAccess world, BlockPos pos, EntityPlayer player) {
        return world instanceof World ? findSafeSpawn((World) world, pos) : pos.up();
    }

    @Nullable
    private static BlockPos findSafeSpawn(World world, BlockPos pos) {
        if (hasRoomForPlayer(world, pos.up())) {
            return pos.up();
        }
        for (int dy = 0; dy <= 1; dy++) {
            for (EnumFacing facing : EnumFacing.HORIZONTALS) {
                BlockPos candidate = pos.offset(facing).up(dy);
                if (hasRoomForPlayer(world, candidate)) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private static boolean hasRoomForPlayer(World world, BlockPos feet) {
        if (feet.getY() < 1 || feet.getY() + 1 >= world.getActualHeight()) {
            return false;
        }
        IBlockState below = world.getBlockState(feet.down());
        return (below.isTopSolid() || below.getBlock() instanceof BlockRespawnObelisk) && isFreeSpace(world.getBlockState(feet)) && isFreeSpace(world.getBlockState(feet.up()));
    }

    private static boolean isFreeSpace(IBlockState state) {
        return !state.getMaterial().isSolid() && !state.getMaterial().isLiquid();
    }

    private static void clearSpawnIfHere(World world, BlockPos pos, EntityPlayer player) {
        int dimension = world.provider.getDimension();
        if (!pos.equals(player.getBedLocation(dimension))) {
            return;
        }
        player.setSpawnChunk(null, false, dimension);
        if (player.hasSpawnDimension() && player.getSpawnDimension() == dimension) {
            player.setSpawnDimension(null);
        }
    }

    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (state.getValue(TYPE) == ObeliskType.INACTIVE && !playerIn.isSneaking()) {
            int dimension = worldIn.provider.getDimension();
            if (dimension == -1 && !Config.canRespawnInNether) {
                return false;
            }
            if (findSafeSpawn(worldIn, pos) == null) {
                if (!worldIn.isRemote) {
                    playerIn.sendStatusMessage(new TextComponentTranslation("msg.natura.respawn_obelisk.obstructed"), true);
                }
                return true;
            }

            playerIn.setSpawnChunk(pos, false, dimension);
            playerIn.setSpawnDimension(dimension);

            if (!worldIn.isRemote) {
                playerIn.sendStatusMessage(new TextComponentTranslation("msg.natura.respawn_obelisk.activate"), true);
            }

            worldIn.setBlockState(pos, this.getDefaultState().withProperty(TYPE, ObeliskType.ACTIVE), 3);

            worldIn.playSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, SoundEvents.BLOCK_END_PORTAL_FRAME_FILL, SoundCategory.BLOCKS, 0.5F, worldIn.rand.nextFloat() * 0.4F + 0.8F, false);
            return true;
        } else if (state.getValue(TYPE) == ObeliskType.ACTIVE && !playerIn.isSneaking()) {
            clearSpawnIfHere(worldIn, pos, playerIn);

            if (!worldIn.isRemote) {
                playerIn.sendStatusMessage(new TextComponentTranslation("msg.natura.respawn_obelisk.deactivate"), true);
            }

            worldIn.setBlockState(pos, this.getDefaultState().withProperty(TYPE, ObeliskType.INACTIVE), 3);
            worldIn.playSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, SoundEvents.ENTITY_ENDEREYE_DEATH, SoundCategory.BLOCKS, 0.5F, worldIn.rand.nextFloat() * 0.4F + 0.8F, false);
            return true;
        }

        return false;
    }

    @Override
    public boolean isBed(IBlockState state, IBlockAccess world, BlockPos pos, Entity player) {
        return state.getValue(TYPE) == ObeliskType.ACTIVE;
    }

    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        if (state.getValue(TYPE) == ObeliskType.ACTIVE) {
            return 7;
        }

        return super.getLightValue(state, world, pos);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState stateIn, World worldIn, BlockPos pos, Random rand) {
        if (stateIn.getValue(TYPE) == ObeliskType.ACTIVE) {
            for (int i = 0; i < 2; i++) {
                double x = pos.getX() + rand.nextFloat() * 3 - 1;
                double y = pos.getY() + rand.nextFloat() * 2;
                double z = pos.getZ() + rand.nextFloat() * 3 - 1;

                worldIn.spawnParticle(EnumParticleTypes.PORTAL, x, y, z, 0.0D, 0.0D, 0.0D, new int[0]);
                worldIn.spawnParticle(EnumParticleTypes.SPELL_WITCH, x, y, z, 0.0D, 0.0D, 0.0D, new int[0]);
            }
        }
    }

    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }

    @Override
    public void onBlockHarvested(World worldIn, BlockPos pos, IBlockState state, EntityPlayer player) {
        clearSpawnIfHere(worldIn, pos, player);
    }

    public enum ObeliskType implements IStringSerializable, EnumBlock.IEnumMeta {
        INACTIVE, ACTIVE;

        public final int meta;

        ObeliskType() {
            this.meta = this.ordinal();
        }

        @Override
        public String getName() {
            return this.toString().toLowerCase(Locale.US);
        }

        @Override
        public int getMeta() {
            return this.meta;
        }
    }
}
