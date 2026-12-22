#!/usr/bin/env python3
"""Sinh lang/vi_vn.json từ en_us.json (bỏ khóa vạc/chất lỏng/cấu hình NeoForge)."""
import json, re, sys
L = sys.argv[1] + '/src/main/resources/assets/fruitsdelight/lang'
en = json.load(open(f'{L}/en_us.json'))
FR = {'apple': 'táo', 'bayberry': 'thanh mai', 'blueberry': 'việt quất', 'chorus': 'quả Chorus', 'cranberry': 'nam việt quất',
      'durian': 'sầu riêng', 'fig': 'sung', 'glowberry': 'quả mọng phát sáng', 'hamimelon': 'dưa Hami', 'hawberry': 'sơn tra',
      'kiwi': 'kiwi', 'lemon': 'chanh vàng', 'lychee': 'vải', 'mango': 'xoài', 'mangosteen': 'măng cụt', 'melon': 'dưa hấu',
      'orange': 'cam', 'peach': 'đào', 'pear': 'lê', 'persimmon': 'hồng', 'pineapple': 'dứa', 'sweetberry': 'quả mọng ngọt'}
PAT = {'jam': 'Mứt {}', 'jello': 'Thạch {}', 'jam_block': 'Khối mứt {}', 'jello_block': 'Khối thạch {}', 'crate': 'Thùng {}',
       'leaves': 'Lá {}', 'sapling': 'Cây non {}', 'bush': 'Bụi {}', 'tree': 'Cây {}'}
FIX = {
 'block.fruitsdelight.attached_hamimelon_stem': 'Thân dưa Hami đã kết trái', 'block.fruitsdelight.hamimelon_stem': 'Thân dưa Hami',
 'block.fruitsdelight.durian': 'Sầu riêng', 'block.fruitsdelight.fig_pudding': 'Bánh pudding sung', 'block.fruitsdelight.hamimelon': 'Dưa Hami',
 'block.fruitsdelight.mangosteen_cake': 'Bánh măng cụt', 'block.fruitsdelight.pineapple': 'Cây dứa', 'block.fruitsdelight.pineapple_fried_rice': 'Cơm chiên dứa',
 'block.fruitsdelight.wild_pineapple': 'Dứa dại', 'item.fruitsdelight.durian_sapling': 'Hạt sầu riêng',
 'item.fruitsdelight.baked_durian': 'Sầu riêng nướng', 'item.fruitsdelight.baked_pear': 'Lê nướng', 'item.fruitsdelight.bayberry': 'Thanh mai',
 'item.fruitsdelight.bayberry_cookie': 'Bánh quy thanh mai', 'item.fruitsdelight.bayberry_soup': 'Canh thanh mai', 'item.fruitsdelight.bellini_cocktail': 'Cocktail Bellini',
 'item.fruitsdelight.blueberry': 'Việt quất', 'item.fruitsdelight.blueberry_custard': 'Kem trứng việt quất', 'item.fruitsdelight.blueberry_muffin': 'Bánh muffin việt quất',
 'item.fruitsdelight.bowl_of_pineapple_fried_rice': 'Bát cơm chiên dứa', 'item.fruitsdelight.cranberry': 'Nam việt quất', 'item.fruitsdelight.cranberry_cookie': 'Bánh quy nam việt quất',
 'item.fruitsdelight.cranberry_muffin': 'Bánh muffin nam việt quất', 'item.fruitsdelight.dried_persimmon': 'Hồng sấy', 'item.fruitsdelight.durian_flesh': 'Múi sầu riêng',
 'item.fruitsdelight.durian_helmet': 'Mũ sầu riêng', 'item.fruitsdelight.durian_pie': 'Bánh nướng sầu riêng', 'item.fruitsdelight.durian_shell': 'Vỏ sầu riêng',
 'item.fruitsdelight.fig': 'Sung', 'item.fruitsdelight.fig_chicken_stew': 'Gà hầm sung', 'item.fruitsdelight.fig_pudding_slice': 'Miếng pudding sung',
 'item.fruitsdelight.fig_tart': 'Bánh tart sung', 'item.fruitsdelight.hamimelon_juice': 'Nước ép dưa Hami', 'item.fruitsdelight.hamimelon_popsicle': 'Kem que dưa Hami',
 'item.fruitsdelight.hamimelon_seeds': 'Hạt dưa Hami', 'item.fruitsdelight.hamimelon_shaved_ice': 'Đá bào dưa Hami', 'item.fruitsdelight.hamimelon_slice': 'Miếng dưa Hami',
 'item.fruitsdelight.hawberry': 'Sơn tra', 'item.fruitsdelight.hawberry_roll': 'Cuộn sơn tra', 'item.fruitsdelight.hawberry_sheet': 'Bánh sơn tra',
 'item.fruitsdelight.hawberry_stick': 'Kẹo hồ lô sơn tra', 'item.fruitsdelight.hawberry_tea': 'Trà sơn tra', 'item.fruitsdelight.jam_bread': 'Bánh mì phết mứt',
 'item.fruitsdelight.kiwi': 'Kiwi', 'item.fruitsdelight.kiwi_juice': 'Nước ép kiwi', 'item.fruitsdelight.kiwi_popsicle': 'Kem que kiwi',
 'item.fruitsdelight.lemon': 'Chanh vàng', 'item.fruitsdelight.lemon_cookie': 'Bánh quy chanh', 'item.fruitsdelight.lemon_juice': 'Nước chanh',
 'item.fruitsdelight.lemon_seeds': 'Hạt chanh vàng', 'item.fruitsdelight.lemon_slice': 'Lát chanh', 'item.fruitsdelight.lemon_tart': 'Bánh tart chanh',
 'item.fruitsdelight.lychee': 'Vải', 'item.fruitsdelight.lychee_cherry_tea': 'Trà vải anh đào', 'item.fruitsdelight.lychee_chicken': 'Gà sốt vải',
 'item.fruitsdelight.mango': 'Xoài', 'item.fruitsdelight.mango_milkshake': 'Sữa lắc xoài', 'item.fruitsdelight.mango_salad': 'Gỏi xoài',
 'item.fruitsdelight.mango_tea': 'Trà xoài', 'item.fruitsdelight.mangosteen': 'Măng cụt', 'item.fruitsdelight.mangosteen_tea': 'Trà măng cụt',
 'item.fruitsdelight.orange': 'Cam', 'item.fruitsdelight.orange_chicken': 'Gà sốt cam', 'item.fruitsdelight.orange_juice': 'Nước cam',
 'item.fruitsdelight.orange_marinated_pork': 'Thịt heo ướp cam', 'item.fruitsdelight.orange_slice': 'Lát cam', 'item.fruitsdelight.peach': 'Đào',
 'item.fruitsdelight.peach_tea': 'Trà đào', 'item.fruitsdelight.pear': 'Lê', 'item.fruitsdelight.pear_juice': 'Nước ép lê',
 'item.fruitsdelight.pear_with_rock_sugar': 'Lê chưng đường phèn', 'item.fruitsdelight.persimmon': 'Hồng', 'item.fruitsdelight.persimmon_cookie': 'Bánh quy hồng',
 'item.fruitsdelight.pineapple': 'Dứa', 'item.fruitsdelight.pineapple_marinated_pork': 'Thịt heo ướp dứa', 'item.fruitsdelight.pineapple_pie': 'Bánh nướng dứa',
 'item.fruitsdelight.pineapple_sapling': 'Chồi dứa', 'item.fruitsdelight.pineapple_slice': 'Lát dứa',
 'itemGroup.fruitsdelight.fruits_delight': 'Fruits Delight', 'fruitsdelight.title': 'Fruits Delight',
 'fruitsdelight.tooltip.allow_jam': 'Nhận hiệu ứng từ mứt đã phết lên', 'fruitsdelight.tooltip.chance': '%1$s (tỉ lệ %2$s%%)',
 'fruitsdelight.tooltip.durian_seed': 'Cho đánh hơi thú ăn để xóa thời gian chờ đánh hơi',
 'fruitsdelight.tooltip.jam_block': 'Dính, nhưng không dính vào khối dính khác.', 'fruitsdelight.tooltip.jam_content': 'Gồm:',
 'fruitsdelight.tooltip.jello_block': 'Trơn. Dính vào khối dính và khối thạch/mứt cùng loại.', 'fruitsdelight.tooltip.place': 'Ngồi xuống + chuột phải để đặt',
}
EFF = {'alienating': ('Xa lánh', 'Khiến sinh vật xung quanh không có hiệu ứng này bị Ghê tởm và Suy nhược'),
       'appetizing': ('Thèm ăn', 'Ăn uống được cả khi đã no.'),
       'astringent': ('Chát', 'Tăng ma sát khi đi trên khối trơn như băng.'),
       'brightening': ('Sáng mắt', 'Miễn nhiễm Mù và Bóng tối'),
       'chorus': ('Quả Chorus', 'Dịch chuyển ngẫu nhiên'),
       'cycling': ('Tuần hoàn', 'Mỗi giây rơi ra 1 cấp kinh nghiệm thành quả cầu'),
       'digesting': ('Tiêu hóa', 'Dinh dưỡng dư thừa chuyển thành độ bão hòa.'),
       'disgusted': ('Ghê tởm', 'Sinh vật có hiệu ứng này không sinh sản'),
       'heal_aura': ('Hào quang hồi máu', 'Hồi máu tức thì cho sinh vật xung quanh'),
       'leaf_piercing': ('Xuyên lá', 'Vật bắn của bạn bay xuyên qua lá cây'),
       'lozenge': ('Viên ngậm', 'Ăn uống nhanh hơn.'),
       'rage_aura': ('Hào quang thịnh nộ', 'Sinh vật xung quanh trở nên thù địch với bạn'),
       'recovering': ('Hồi phục', 'Miễn nhiễm Độc và Khô héo'),
       'refreshing': ('Sảng khoái', 'Miễn nhiễm Mệt mỏi khi đào'),
       'shrinking': ('Thu nhỏ', 'Ngồi xuống để chui vào khe cao 1 khối.'),
       'sliding': ('Trượt', 'Giảm ma sát giữa thuyền và mặt khối.'),
       'suspicious_smell': ('Mùi khả nghi', 'Thấy hiệu ứng của súp khả nghi và dễ tìm cát khả nghi'),
       'sweetening': ('Ngọt ngào', 'Miễn nhiễm Chậm chạp')}
F = '|'.join(sorted(FR, key=len, reverse=True))
vi = {}
miss = []
for k in en:
    if k.startswith('fluid.') or 'configuration' in k or 'cauldron' in k or '.jei.' in k: continue
    if k in FIX: vi[k] = FIX[k]; continue
    m = re.fullmatch(r'block\.fruitsdelight\.potted_(' + F + ')_sapling', k)
    if m: vi[k] = 'Chậu cây non ' + FR[m.group(1)]; continue
    m = re.fullmatch(r'(?:item|block)\.fruitsdelight\.(' + F + ')_(jam|jello|jam_block|jello_block|crate|leaves|sapling|bush|tree)', k)
    if m: vi[k] = PAT[m.group(2)].format(FR[m.group(1)]); continue
    m = re.fullmatch(r'effect\.fruitsdelight\.(\w+?)(\.desc|\.description)?', k)
    if m and m.group(1) in EFF:
        vi[k] = EFF[m.group(1)][0 if not m.group(2) else 1]; continue
    miss.append(k)
json.dump(dict(sorted(vi.items())), open(f'{L}/vi_vn.json', 'w'), indent=2, ensure_ascii=False)
print(len(vi), 'khóa; thiếu:', miss)
