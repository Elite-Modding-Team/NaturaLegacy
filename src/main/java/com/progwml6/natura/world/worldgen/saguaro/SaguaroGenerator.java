package com.progwml6.natura.world.worldgen.saguaro;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSand;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import com.progwml6.natura.common.config.Config;
import com.progwml6.natura.overworld.NaturaOverworld;

public class SaguaroGenerator implements IWorldGenerator
{
    public final IBlockState saguaro;
    public final boolean findGround;
    public final boolean isBaby;
    private Random rand;
    private World world;
    private BlockPos basePos = BlockPos.ORIGIN;

    public SaguaroGenerator(IBlockState saguaro, boolean findGround, boolean isBaby)
    {
        this.saguaro = saguaro;
        this.findGround = findGround;
        this.isBaby = isBaby;
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider)
    {
    }

    // The generator is shared and keeps per-tree state, but neighbor chunk population can call it again while it runs
    private boolean generating;

    public void generateSaguaro(Random random, World worldIn, BlockPos position)
    {
        if (this.generating) return;
        this.generating = true;
        try
        {
            this.generateSaguaroUnguarded(random, worldIn, position);
        }
        finally
        {
            this.generating = false;
        }
    }

    private void generateSaguaroUnguarded(Random random, World worldIn, BlockPos position)
    {
        this.world = worldIn;

        if (this.findGround)
        {
            this.basePos = this.findGround(worldIn, position);

            if (position.getY() < 0)
            {
                return;
            }

            if (!this.blocksMatch(worldIn, position))
            {
                return;
            }
        }
        else
        {
            this.basePos = position;
        }

        this.rand = new Random(random.nextLong());

        if (this.validSaguaroLocation())
        {
            this.generateSaguaro();
        }
        this.world = null; //Fix vanilla Mem leak, holds latest world
    }

    void generateSaguaro()
    {
        if (this.rand.nextInt(20) == 0)
        {
            this.generateCactusTree();
        }
        else
        {
            this.generateSmallCactus();
        }
    }

    void generateCactusTree()
    {
        for (int height = 0; height < 6; height++)
        {
            this.setBlock(this.basePos.up(height));
        }

        this.setBlock(this.basePos.up(2).east());
        this.setBlock(this.basePos.up(2).west());
        this.setBlock(this.basePos.up(2).south());
        this.setBlock(this.basePos.up(2).north());

        for (int height = 0; height < 2; height++)
        {
            BlockPos pos = this.basePos.up(height + 2);
            this.setBlock(pos.east(2));
            this.setBlock(pos.west(2));
            this.setBlock(pos.south(2));
            this.setBlock(pos.north(2));

            pos = this.basePos.up(height + 3);
            this.setBlock(pos.east(3));
            this.setBlock(pos.west(3));
            this.setBlock(pos.south(3));
            this.setBlock(pos.north(3));

            pos = this.basePos.up(height + 5);
            this.setBlock(pos.east());
            this.setBlock(pos.west());
            this.setBlock(pos.south());
            this.setBlock(pos.north());
        }
    }

    void generateSmallCactus()
    {
        int height = this.rand.nextInt(4) + 3;

        for (int i = 0; i < height; i++)
        {
            this.setBlock(this.basePos.up(i));
        }

        int branchY = height >= 5 ? 2 : 1;

        int size;

        BlockPos pos = this.basePos.up(branchY);

        if (this.rand.nextBoolean())
        {
            size = this.rand.nextInt(height - branchY) + branchY - this.rand.nextInt(3);

            for (int branch = 0; branch < size; branch++)
            {
                this.setBlock(pos.up(branch).east());
            }

        }

        if (this.rand.nextBoolean())
        {
            size = this.rand.nextInt(height - branchY) + branchY - this.rand.nextInt(3);

            for (int branch = 0; branch < size; branch++)
            {
                this.setBlock(pos.up(branch).west());
            }
        }

        if (this.rand.nextBoolean())
        {
            size = this.rand.nextInt(height - branchY) + branchY - this.rand.nextInt(3);

            for (int branch = 0; branch < size; branch++)
            {
                this.setBlock(pos.up(branch).south());
            }
        }

        if (this.rand.nextBoolean())
        {
            size = this.rand.nextInt(height - branchY) + branchY - this.rand.nextInt(3);

            for (int branch = 0; branch < size; branch++)
            {
                this.setBlock(pos.up(branch).north());
            }
        }
    }

    void setBlock(BlockPos pos)
    {
        if (!this.world.getBlockState(pos).isOpaqueCube())
        {
            this.world.setBlockState(pos, this.saguaro, 2);
        }
    }

    BlockPos findGround(World world, BlockPos pos)
    {
        int returnHeight = 0;

        int height = pos.getY();

        if (world.getWorldType() == WorldType.FLAT && this.isBaby)
        {
            do
            {
                BlockPos position = new BlockPos(pos.getX(), height, pos.getZ());

                Block block = world.getBlockState(position).getBlock();

                if (block instanceof BlockSand && !world.getBlockState(position.up()).isFullBlock())
                {
                    returnHeight = height + 1;
                    break;
                }

                height--;
            } while (height > Config.flatSeaLevel);
        }
        else
        {
            do
            {
                BlockPos position = new BlockPos(pos.getX(), height, pos.getZ());

                Block block = world.getBlockState(position).getBlock();

                if (block instanceof BlockSand && !world.getBlockState(position.up()).isFullBlock())
                {
                    returnHeight = height + 1;
                    break;
                }

                height--;
            } while (height > Config.seaLevel);
        }
        return new BlockPos(pos.getX(), returnHeight, pos.getZ());
    }

    private boolean blocksMatch(World world, BlockPos pos)
    {
        Block underBlock = world.getBlockState(pos.down()).getBlock();

        return underBlock instanceof BlockSand;
    }

    private boolean validSaguaroLocation()
    {
        BlockPos down = this.basePos.down();

        IBlockState currentState = this.world.getBlockState(this.basePos);
        Block currentBlock = currentState.getBlock();

        IBlockState stateBelow = this.world.getBlockState(down);
        Block blockBelow = stateBelow.getBlock();

        if (!this.world.isAirBlock(this.basePos))
        {
            if (currentBlock == NaturaOverworld.saguaroBaby)
            {
                return blockBelow.canSustainPlant(stateBelow, this.world, down, net.minecraft.util.EnumFacing.UP, NaturaOverworld.saguaro);
            }
            else
            {
                return false;
            }
        }
        else
        {
            return blockBelow.canSustainPlant(stateBelow, this.world, down, net.minecraft.util.EnumFacing.UP, NaturaOverworld.saguaro);
        }
    }
}
