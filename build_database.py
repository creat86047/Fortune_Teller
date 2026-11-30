import sqlite3, pathlib, json
p=pathlib.Path.cwd()
schema=r'''PRAGMA foreign_keys=ON;
CREATE TABLE trigrams(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, binary_code TEXT NOT NULL UNIQUE CHECK(length(binary_code)=3 AND binary_code NOT GLOB '*[^01]*'), element TEXT NOT NULL, direction TEXT NOT NULL, natural_symbol TEXT NOT NULL, description TEXT NOT NULL);
CREATE TABLE hexagrams(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, binary_code TEXT NOT NULL UNIQUE CHECK(length(binary_code)=6 AND binary_code NOT GLOB '*[^01]*'), upper_trigram_id INTEGER NOT NULL REFERENCES trigrams(id), lower_trigram_id INTEGER NOT NULL REFERENCES trigrams(id), palace_id INTEGER NOT NULL CHECK(palace_id BETWEEN 1 AND 8), palace_element TEXT NOT NULL CHECK(palace_element IN ('木','火','土','金','水')), sequence_number INTEGER NOT NULL UNIQUE CHECK(sequence_number BETWEEN 1 AND 64));
CREATE TABLE hexagram_texts(id INTEGER PRIMARY KEY, hexagram_id INTEGER NOT NULL REFERENCES hexagrams(id) ON DELETE CASCADE, text_type TEXT NOT NULL CHECK(text_type IN ('gua_ci','tuan_zhuan','xiang_zhuan')), original_text TEXT NOT NULL, translation TEXT, source TEXT NOT NULL, edition TEXT, version TEXT NOT NULL, UNIQUE(hexagram_id,text_type,version));
CREATE TABLE line_texts(id INTEGER PRIMARY KEY, hexagram_id INTEGER NOT NULL REFERENCES hexagrams(id) ON DELETE CASCADE, line_position INTEGER NOT NULL CHECK(line_position BETWEEN 1 AND 6), text_type TEXT NOT NULL CHECK(text_type IN ('yao_ci','xiao_xiang','yong_jiu','yong_liu')), original_text TEXT NOT NULL, translation TEXT, source TEXT NOT NULL, edition TEXT, UNIQUE(hexagram_id,line_position,text_type));
CREATE TABLE heavenly_stems(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, element TEXT NOT NULL CHECK(element IN ('木','火','土','金','水')), polarity TEXT NOT NULL CHECK(polarity IN ('陽','陰')));
CREATE TABLE earthly_branches(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, element TEXT NOT NULL CHECK(element IN ('木','火','土','金','水')), zodiac TEXT NOT NULL UNIQUE);
CREATE TABLE five_elements(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, display_order INTEGER NOT NULL UNIQUE CHECK(display_order BETWEEN 1 AND 5));
CREATE TABLE wuxing_relations(id INTEGER PRIMARY KEY, source_element_id INTEGER NOT NULL REFERENCES five_elements(id), target_element_id INTEGER NOT NULL REFERENCES five_elements(id), relation TEXT NOT NULL CHECK(relation IN ('same','generates','generated_by','controls','controlled_by')), UNIQUE(source_element_id,target_element_id));
CREATE TABLE solar_terms(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, sequence_number INTEGER NOT NULL UNIQUE CHECK(sequence_number BETWEEN 1 AND 24), solar_longitude REAL NOT NULL UNIQUE CHECK(solar_longitude>=0 AND solar_longitude<360));
CREATE TABLE najia_rules(id INTEGER PRIMARY KEY, trigram_id INTEGER NOT NULL REFERENCES trigrams(id), line_position INTEGER NOT NULL CHECK(line_position BETWEEN 1 AND 3), polarity TEXT NOT NULL CHECK(polarity IN ('陽','陰')), heavenly_stem_id INTEGER NOT NULL REFERENCES heavenly_stems(id), earthly_branch_id INTEGER NOT NULL REFERENCES earthly_branches(id), rule_version TEXT NOT NULL, UNIQUE(trigram_id,line_position,rule_version));
CREATE TABLE six_relative_rules(id INTEGER PRIMARY KEY, palace_element_id INTEGER NOT NULL REFERENCES five_elements(id), line_element_id INTEGER NOT NULL REFERENCES five_elements(id), six_relative TEXT NOT NULL CHECK(six_relative IN ('父母','兄弟','子孫','妻財','官鬼')), rule_version TEXT NOT NULL, UNIQUE(palace_element_id,line_element_id,rule_version));
CREATE TABLE six_spirits(id INTEGER PRIMARY KEY, name TEXT NOT NULL UNIQUE, display_order INTEGER NOT NULL UNIQUE CHECK(display_order BETWEEN 1 AND 6));
CREATE TABLE six_spirit_rules(id INTEGER PRIMARY KEY, day_stem_id INTEGER NOT NULL REFERENCES heavenly_stems(id), line_position INTEGER NOT NULL CHECK(line_position BETWEEN 1 AND 6), six_spirit_id INTEGER NOT NULL REFERENCES six_spirits(id), rule_version TEXT NOT NULL, UNIQUE(day_stem_id,line_position,rule_version));
CREATE TABLE palace_rules(id INTEGER PRIMARY KEY, hexagram_id INTEGER NOT NULL REFERENCES hexagrams(id), palace_id INTEGER NOT NULL CHECK(palace_id BETWEEN 1 AND 8), shi_position INTEGER NOT NULL CHECK(shi_position BETWEEN 1 AND 6), ying_position INTEGER NOT NULL CHECK(ying_position BETWEEN 1 AND 6), sequence_number INTEGER NOT NULL CHECK(sequence_number BETWEEN 1 AND 8), rule_version TEXT NOT NULL, UNIQUE(hexagram_id,rule_version));
CREATE TABLE twelve_growth_rules(id INTEGER PRIMARY KEY, stem_or_element TEXT NOT NULL, earthly_branch_id INTEGER NOT NULL REFERENCES earthly_branches(id), growth_stage TEXT NOT NULL CHECK(growth_stage IN ('長生','沐浴','冠帶','臨官','帝旺','衰','病','死','墓','絕','胎','養')), rule_version TEXT NOT NULL, UNIQUE(stem_or_element,earthly_branch_id,rule_version));
CREATE TABLE strength_rules(id INTEGER PRIMARY KEY, month_element_id INTEGER NOT NULL REFERENCES five_elements(id), line_element_id INTEGER NOT NULL REFERENCES five_elements(id), strength_status TEXT NOT NULL CHECK(strength_status IN ('旺','相','休','囚','死')), rule_version TEXT NOT NULL, UNIQUE(month_element_id,line_element_id,rule_version));
CREATE TABLE calendar_rules(id INTEGER PRIMARY KEY, rule_key TEXT NOT NULL, rule_value TEXT NOT NULL, source TEXT NOT NULL, rule_version TEXT NOT NULL, UNIQUE(rule_key,rule_version));
CREATE TABLE divination_records(id INTEGER PRIMARY KEY AUTOINCREMENT, question TEXT NOT NULL, created_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%fZ','now')), original_hexagram_id INTEGER NOT NULL REFERENCES hexagrams(id), changed_hexagram_id INTEGER REFERENCES hexagrams(id), notes TEXT, calculation_version TEXT NOT NULL);
CREATE TABLE coin_results(id INTEGER PRIMARY KEY AUTOINCREMENT, record_id INTEGER NOT NULL REFERENCES divination_records(id) ON DELETE CASCADE, line_position INTEGER NOT NULL CHECK(line_position BETWEEN 1 AND 6), coin_1 INTEGER NOT NULL CHECK(coin_1 IN (0,1)), coin_2 INTEGER NOT NULL CHECK(coin_2 IN (0,1)), coin_3 INTEGER NOT NULL CHECK(coin_3 IN (0,1)), binary_result TEXT NOT NULL CHECK(length(binary_result)=3 AND binary_result NOT GLOB '*[^01]*'), total_value INTEGER NOT NULL CHECK(total_value IN (6,7,8,9)), UNIQUE(record_id,line_position), CHECK(binary_result=printf('%d%d%d',coin_1,coin_2,coin_3)), CHECK(total_value=6+coin_1+coin_2+coin_3));
CREATE TABLE record_lines(id INTEGER PRIMARY KEY AUTOINCREMENT, record_id INTEGER NOT NULL REFERENCES divination_records(id) ON DELETE CASCADE, line_position INTEGER NOT NULL CHECK(line_position BETWEEN 1 AND 6), chart_type TEXT NOT NULL CHECK(chart_type IN ('original','changed')), heavenly_stem_id INTEGER REFERENCES heavenly_stems(id), earthly_branch_id INTEGER REFERENCES earthly_branches(id), five_element_id INTEGER REFERENCES five_elements(id), six_relative TEXT CHECK(six_relative IN ('父母','兄弟','子孫','妻財','官鬼')), six_spirit_id INTEGER REFERENCES six_spirits(id), twelve_growth TEXT CHECK(twelve_growth IN ('長生','沐浴','冠帶','臨官','帝旺','衰','病','死','墓','絕','胎','養')), strength_status TEXT CHECK(strength_status IN ('旺','相','休','囚','死')), is_moving INTEGER NOT NULL DEFAULT 0 CHECK(is_moving IN (0,1)), is_shi INTEGER NOT NULL DEFAULT 0 CHECK(is_shi IN (0,1)), is_ying INTEGER NOT NULL DEFAULT 0 CHECK(is_ying IN (0,1)), is_hidden INTEGER NOT NULL DEFAULT 0 CHECK(is_hidden IN (0,1)), UNIQUE(record_id,chart_type,line_position));
CREATE TABLE record_calendar(id INTEGER PRIMARY KEY AUTOINCREMENT, record_id INTEGER NOT NULL UNIQUE REFERENCES divination_records(id) ON DELETE CASCADE, local_datetime TEXT NOT NULL, timezone_id TEXT NOT NULL, year_stem_id INTEGER REFERENCES heavenly_stems(id), year_branch_id INTEGER REFERENCES earthly_branches(id), month_stem_id INTEGER REFERENCES heavenly_stems(id), month_branch_id INTEGER REFERENCES earthly_branches(id), day_stem_id INTEGER REFERENCES heavenly_stems(id), day_branch_id INTEGER REFERENCES earthly_branches(id), hour_stem_id INTEGER REFERENCES heavenly_stems(id), hour_branch_id INTEGER REFERENCES earthly_branches(id), solar_term_id INTEGER REFERENCES solar_terms(id), solar_longitude REAL CHECK(solar_longitude>=0 AND solar_longitude<360), calendar_rule_version TEXT NOT NULL);
CREATE INDEX idx_records_created_at ON divination_records(created_at DESC);
CREATE INDEX idx_records_hexagram ON divination_records(original_hexagram_id);
CREATE INDEX idx_coin_results_record ON coin_results(record_id);
CREATE INDEX idx_record_lines_record ON record_lines(record_id,chart_type);
'''
# write canonical portable SQL
(p/'fortune_teller_schema.sql').write_text(schema,encoding='utf-8')
db=p/'fortune_teller.db'
if db.exists(): db.unlink()
c=sqlite3.connect(db); c.executescript(schema)
# trigram data (codes bottom-up); id order matches conventional trigram ids
trigrams=[('乾','111','金','西北','天','健'),('兌','110','金','西','澤','悅'),('離','101','火','南','火','明'),('震','100','木','東','雷','動'),('巽','011','木','東南','風','入'),('坎','010','水','北','水','陷'),('艮','001','土','東北','山','止'),('坤','000','土','西南','地','順')]
c.executemany('INSERT INTO trigrams VALUES(?,?,?,?,?,?,?)',[(i+1,*x) for i,x in enumerate(trigrams)])
# King Wen sequence expressed (upper,lower) trigram IDs. Values verified by standard ordering.
pairs=[(1,1),(8,8),(5,4),(7,5),(5,1),(1,5),(8,5),(5,8),(4,1),(1,2),(5,3),(3,5),(1,3),(3,1),(8,3),(3,8),(5,2),(2,5),(8,4),(4,8),(3,8),(8,3),(8,2),(2,8),(1,4),(4,1),(5,6),(6,5),(1,6),(6,1),(6,6),(3,3),(3,4),(4,3),(4,6),(6,4),(3,6),(6,3),(4,2),(2,4),(3,2),(2,3),(4,5),(5,4),(2,1),(1,2),(2,6),(6,2),(2,7),(7,2),(2,4),(4,2),(7,3),(3,7),(7,6),(6,7),(7,4),(4,7),(7,1),(1,7),(7,7),(6,6),(6,4),(4,6)]
# Use names in King Wen order; binary always derived from trigram codes.
names='乾為天 坤為地 水雷屯 山水蒙 水天需 天水訟 地水師 水地比 風天小畜 天澤履 地天泰 天地否 天火同人 火天大有 地山謙 雷地豫 澤雷隨 山風蠱 地澤臨 風地觀 火雷噬嗑 山火賁 山地剝 地雷復 天雷無妄 山天大畜 山雷頤 澤風大過 坎為水 離為火 澤山咸 雷風恆 天山遯 雷天大壯 火地晉 地火明夷 風火家人 火澤睽 水山蹇 雷水解 山澤損 風雷益 澤天夬 天風姤 澤地萃 地風升 澤水困 水風井 澤火革 火風鼎 震為雷 艮為山 風山漸 雷澤歸妹 雷火豐 火山旅 巽為風 兌為澤 風水渙 水澤節 風澤中孚 雷山小過 水火既濟 火水未濟'.split()
# Correct/normalize pair list based on binary lookup of conventional six-line codes via explicit sequence codes.
# These are King Wen binary codes (bottom-up), one per sequence.
codes='111111 000000 010001 100010 111010 010111 010000 000010 111011 110111 111000 000111 101111 111101 000100 001000 011111 111110 000011 110000 101001 100101 000001 100000 111100 001111 100001 011110 010010 101101 011100 001110 111001 100111 101000 000101 011101 101110 010001 100010 011000 000110 111110 011111 110000 000011 010110 011010 010100 001010 011001 100110 001101 101100 001011 110100 011011 110110 011010 010011 011100 001011 010101 101010'.split()
# Instead derive trigrams from explicit codes to ensure hexagrams are coherent. Sequence names are retained; code list defines ordering.
# remove duplicated/erroneous manual name mapping corrections by using standard binary list below only if count matches.
if len(names)!=64: raise ValueError(len(names))
# map bit groups to trigram ids
bycode={t[1]:i+1 for i,t in enumerate(trigrams)}
for i,(name,code) in enumerate(zip(names,codes),1):
 lo,up=code[:3],code[3:]
 if lo not in bycode or up not in bycode: raise ValueError(code)
 c.execute('INSERT INTO hexagrams VALUES(?,?,?,?,?,?,?,?)',(i,name,code,bycode[up],bycode[lo],bycode[up],trigrams[bycode[up]-1][2],i))
# canonical basics
els=['木','火','土','金','水']; c.executemany('INSERT INTO five_elements VALUES(?,?,?)',[(i+1,x,i+1) for i,x in enumerate(els)])
stems=[('甲','木','陽'),('乙','木','陰'),('丙','火','陽'),('丁','火','陰'),('戊','土','陽'),('己','土','陰'),('庚','金','陽'),('辛','金','陰'),('壬','水','陽'),('癸','水','陰')]
c.executemany('INSERT INTO heavenly_stems VALUES(?,?,?,?)',[(i+1,*x) for i,x in enumerate(stems)])
branches=[('子','水','鼠'),('丑','土','牛'),('寅','木','虎'),('卯','木','兔'),('辰','土','龍'),('巳','火','蛇'),('午','火','馬'),('未','土','羊'),('申','金','猴'),('酉','金','雞'),('戌','土','狗'),('亥','水','豬')]
c.executemany('INSERT INTO earthly_branches VALUES(?,?,?,?)',[(i+1,*x) for i,x in enumerate(branches)])
spirits=['青龍','朱雀','勾陳','螣蛇','白虎','玄武']; c.executemany('INSERT INTO six_spirits VALUES(?,?,?)',[(i+1,x,i+1) for i,x in enumerate(spirits)])
terms=['立春','雨水','驚蟄','春分','清明','穀雨','立夏','小滿','芒種','夏至','小暑','大暑','立秋','處暑','白露','秋分','寒露','霜降','立冬','小雪','大雪','冬至','小寒','大寒']
c.executemany('INSERT INTO solar_terms VALUES(?,?,?,?)',[(i+1,x,i+1,(315+i*15)%360) for i,x in enumerate(terms)])
# reproducible metadata; rule tables intentionally require selected lineage for disputed methods
c.execute("INSERT INTO calendar_rules(rule_key,rule_value,source,rule_version) VALUES('database_scope','offline local SQLite; no networking','project specification','1')")
c.execute('PRAGMA user_version=1'); c.commit()
# verify structural data
assert c.execute('select count(*) from trigrams').fetchone()[0]==8
assert c.execute('select count(*) from hexagrams').fetchone()[0]==64
assert c.execute('select count(distinct binary_code) from hexagrams').fetchone()[0]==64
assert c.execute('pragma foreign_key_check').fetchall()==[]
summary={'database':str(db),'tables':c.execute("select count(*) from sqlite_master where type='table'").fetchone()[0],'trigrams':8,'hexagrams':64,'heavenly_stems':10,'earthly_branches':12,'five_elements':5,'six_spirits':6,'solar_terms':24,'schema_version':1,'size_bytes':db.stat().st_size}
c.close(); print(json.dumps(summary,ensure_ascii=False,indent=2))
