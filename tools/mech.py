import re, glob, sys
root = sys.argv[1]
BM = 'net.minecraft.world.level.block.BonemealSource'
for f in glob.glob(root + '/src/**/*.java', recursive=True):
    s = open(f).read(); o = s
    s = re.sub(r'CommonHooks\.canCropGrow\([^,]+,[^,]+,[^,]+,\s*([^;]*?)\)\)', r'\1)', s)
    s = re.sub(r'\n\s*CommonHooks\.fireCropGrowPost\([^;]*\);', '', s)
    s = re.sub(r'isValidBonemealTarget\((\w+) (\w+), (\w+) (\w+), (\w+) (\w+)\)', r'isValidBonemealTarget(\1 \2, \3 \4, \5 \6, ' + BM + ' source)', s)
    s = re.sub(r'isBonemealSuccess\((\w+) (\w+), (\w+) (\w+), (\w+) (\w+), (\w+) (\w+)\)', r'isBonemealSuccess(\1 \2, \3 \4, \5 \6, \7 \8, ' + BM + ' source)', s)
    s = re.sub(r'performBonemeal\((\w+) (\w+), (\w+) (\w+), (\w+) (\w+), (\w+) (\w+)\)', r'performBonemeal(\1 \2, \3 \4, \5 \6, \7 \8, ' + BM + ' source)', s)
    s = re.sub(r'InteractionResult\.sidedSuccess\([^)]*\)', 'InteractionResult.SUCCESS', s)
    s = re.sub(r'\.isClientSide(?![\(\w])', '.isClientSide()', s)
    s = s.replace('extends BushBlock', 'extends net.minecraft.world.level.block.VegetationBlock')
    s = re.sub(r'\n\s*(@Override\s*)?protected MapCodec<[^>]*> codec\(\) \{[^}]*\}', '', s)
    s = s.replace('ItemNameBlockItem', 'BlockItem')
    s = re.sub(r', HarvestableBlock\b', '', s); s = re.sub(r'implements HarvestableBlock\s*\{', '{', s)
    s = re.sub(r'implements HarvestableBlock, ', 'implements ', s)
    s = re.sub(r'FDModConfig\.SERVER\.(\w+)\.get\(\)', r'FDConfig.\1', s)
    s = s.replace('import dev.xkmc.fruitsdelight.init.data.FDModConfig;', 'import dev.xkmc.fruitsdelight.util.FDConfig;')
    s = s.replace('ResourceLocation', 'Identifier').replace('net.minecraft.resources.Identifier', 'net.minecraft.resources.Identifier')
    s = s.replace('org.jetbrains.annotations.Nullable', 'org.jspecify.annotations.Nullable')
    s = re.sub(r'import (dev\.xkmc\.(l2\w*)|com\.tterrag|net\.neoforged|dev\.xkmc\.cuisinedelight)[^;]*;\n', '', s)
    s = s.replace('SimpleWeightedRandomList', 'WeightedList').replace('net.minecraft.util.random.WeightedList', 'net.minecraft.util.random.WeightedList')
    s = s.replace('PushReaction.DESTROY', 'PushReaction.POPPED')
    s = s.replace('level.getMaxBuildHeight()', 'level.getMaxY()')
    s = s.replace('MobEffects.DIG_SLOWDOWN', 'MobEffects.MINING_FATIGUE').replace('MobEffects.MOVEMENT_SLOWDOWN', 'MobEffects.SLOWNESS')
    s = re.sub(r'\bUseAnim\b', 'ItemUseAnimation', s)
    if s != o: open(f, 'w').write(s)
for f in glob.glob(root + '/src/**/*.java', recursive=True):
    s = open(f).read(); o = s
    s = re.sub(r'\blevel\.random\b', 'level.getRandom()', s)
    s = s.replace('javax.annotation.Nullable', 'org.jspecify.annotations.Nullable')
    s = s.replace('ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION', 'InteractionResult.TRY_WITH_EMPTY_HAND')
    s = s.replace('import net.minecraft.world.ItemInteractionResult;\n', '').replace('ItemInteractionResult', 'InteractionResult')
    s = re.sub(r'import net\.minecraft\.advancements\.critereon\.[^;]*;\n', '', s)
    s = s.replace('net.minecraft.world.entity.animal.Fox;', 'net.minecraft.world.entity.animal.fox.Fox;')
    s = re.sub(r'import dev\.xkmc\.fruitsdelight\.init\.data\.(LangData|TagRef|FDModConfig);\n', '', s)
    if s != o: open(f, 'w').write(s)
for f in glob.glob(root + '/src/**/*.java', recursive=True):
    s = open(f).read(); o = s
    m = re.search(r'public BlockState updateShape\(BlockState (\w+), Direction (\w+), BlockState (\w+), LevelAccessor (\w+),\s*BlockPos (\w+), BlockPos (\w+)\)', s)
    if m:
        st, d, ns, lv, p, np = m.groups()
        s = s.replace(m.group(0), f'protected BlockState updateShape(BlockState {st}, net.minecraft.world.level.LevelReader {lv}, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos {p}, Direction {d}, BlockPos {np}, BlockState {ns}, net.minecraft.util.RandomSource random)')
        s = s.replace(f'super.updateShape({st}, {d}, {ns}, {lv}, {p}, {np})', f'super.updateShape({st}, {lv}, ticks, {p}, {d}, {np}, {ns}, random)')
    s = re.sub(r'getAnalogOutputSignal\(BlockState (\w+), Level (\w+), BlockPos (\w+)\)', r'getAnalogOutputSignal(BlockState \1, Level \2, BlockPos \3, Direction direction)', s)
    if s != o: open(f, 'w').write(s)
