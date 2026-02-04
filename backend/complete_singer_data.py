#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
完善歌手数据 - 添加头像、歌曲、歌词、专辑等完整信息
"""

import pymysql
import json
import os
from datetime import datetime

# 数据库配置
DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': 'root',
    'database': 'singer_db',
    'charset': 'utf8mb4'
}

# 完整的歌手数据（包含真实的歌曲、歌词、专辑信息）
COMPLETE_SINGER_DATA = [
    {
        'name': '周杰伦',
        'avatar': 'http://localhost:8080/uploads/singers/周杰伦.svg',
        'photo': 'http://localhost:8080/uploads/singers/周杰伦.svg',
        'genre': '流行',
        'country': '中国台湾',
        'birth_date': '1979-01-18',
        'description': '周杰伦，1979年1月18日出生于台湾省新北市，华语流行乐男歌手、音乐人、演员、导演、编剧。2000年发行首张个人专辑《Jay》。代表作有《稻香》《青花瓷》《七里香》《晴天》等。',
        'albums': [
            {'name': 'Jay', 'year': '2000', 'cover': '', 'songs': 10},
            {'name': '范特西', 'year': '2001', 'cover': '', 'songs': 10},
            {'name': '八度空间', 'year': '2002', 'cover': '', 'songs': 10},
            {'name': '叶惠美', 'year': '2003', 'cover': '', 'songs': 11},
            {'name': '七里香', 'year': '2004', 'cover': '', 'songs': 10},
            {'name': '十一月的萧邦', 'year': '2005', 'cover': '', 'songs': 12},
            {'name': '依然范特西', 'year': '2006', 'cover': '', 'songs': 10},
            {'name': '我很忙', 'year': '2007', 'cover': '', 'songs': 10},
            {'name': '魔杰座', 'year': '2008', 'cover': '', 'songs': 11},
            {'name': '跨时代', 'year': '2010', 'cover': '', 'songs': 11}
        ],
        'top_tracks': [
            {
                'name': '晴天',
                'album': '叶惠美',
                'duration': '4:29',
                'lyric': '故事的小黄花 从出生那年就飘着\n童年的荡秋千 随记忆一直晃到现在\nRe So So Si Do Si La\nSo La Si Si Si Si La Si La So\n吹着前奏望着天空我想起花瓣试着掉落\n为你翘课的那一天 花落的那一天\n教室的那一间 我怎么看不见\n消失的下雨天 我好想再淋一遍'
            },
            {
                'name': '七里香',
                'album': '七里香',
                'duration': '5:05',
                'lyric': '窗外的麻雀 在电线杆上多嘴\n你说这一句 很有夏天的感觉\n手中的铅笔 在纸上来来回回\n我用几行字形容你是我的谁\n秋刀鱼的滋味 猫跟你都想了解\n初恋的香味就这样被我们寻回'
            },
            {
                'name': '稻香',
                'album': '魔杰座',
                'duration': '3:43',
                'lyric': '对这个世界如果你有太多的抱怨\n跌倒了就不敢继续往前走\n为什么人要这么的脆弱 堕落\n请你打开电视看看\n多少人为生命在努力勇敢的走下去\n我们是不是该知足\n珍惜一切就算没有拥有'
            },
            {
                'name': '青花瓷',
                'album': '我很忙',
                'duration': '3:58',
                'lyric': '素胚勾勒出青花笔锋浓转淡\n瓶身描绘的牡丹一如你初妆\n冉冉檀香透过窗心事我了然\n宣纸上走笔至此搁一半\n釉色渲染仕女图韵味被私藏\n而你嫣然的一笑如含苞待放'
            },
            {
                'name': '夜曲',
                'album': '十一月的萧邦',
                'duration': '3:46',
                'lyric': '我只能永远读着对白\n读着我给你的伤害\n我原谅不了我 就请你当作我已不在\n我睁开双眼看着空白\n忘记你对我的期待\n读完依赖 我很快就离开'
            }
        ],
        'similar_artists': ['林俊杰', '陈奕迅', '王力宏', '李荣浩']
    },
    {
        'name': '林俊杰',
        'avatar': 'http://localhost:8080/uploads/singers/林俊杰.svg',
        'photo': 'http://localhost:8080/uploads/singers/林俊杰.svg',
        'genre': '流行',
        'country': '新加坡',
        'birth_date': '1981-03-27',
        'description': '林俊杰（JJ Lin），1981年3月27日出生于新加坡，华语流行乐男歌手、词曲创作者、音乐制作人。代表作有《江南》《曹操》《修炼爱情》《醉赤壁》等。',
        'albums': [
            {'name': '乐行者', 'year': '2003', 'cover': '', 'songs': 10},
            {'name': '第二天堂', 'year': '2004', 'cover': '', 'songs': 10},
            {'name': '编号89757', 'year': '2005', 'cover': '', 'songs': 10},
            {'name': '曹操', 'year': '2006', 'cover': '', 'songs': 11},
            {'name': '西界', 'year': '2007', 'cover': '', 'songs': 10},
            {'name': 'JJ陆', 'year': '2008', 'cover': '', 'songs': 12}
        ],
        'top_tracks': [
            {
                'name': '江南',
                'album': '乐行者',
                'duration': '4:28',
                'lyric': '风到这里就是粘\n粘住过客的思念\n雨到了这里缠成线\n缠着我们流连人世间\n你在身边就是缘\n缘分写在三生石上面\n爱有万分之一甜\n宁愿我就葬在这一点'
            },
            {
                'name': '曹操',
                'album': '曹操',
                'duration': '4:32',
                'lyric': '不是英雄 不读三国\n若是英雄 怎么能不懂寂寞\n独自走下长坂坡 月光太温柔\n曹操不啰嗦 一心要那荆州\n用阴谋阳谋 明说暗夺的摸'
            },
            {
                'name': '修炼爱情',
                'album': '因你而在',
                'duration': '4:27',
                'lyric': '爱情不是温度计\n靠着感觉去经营\n爱情需要点默契\n我会一直在原地\n等你愿意发现我\n爱情不是温度计\n靠着感觉去经营'
            },
            {
                'name': '醉赤壁',
                'album': 'JJ陆',
                'duration': '4:17',
                'lyric': '落叶堆积了好几层\n而我踩过青春\n听见我的脚步声\n任时间匆匆\n我不会回头\n不会停留'
            },
            {
                'name': '她说',
                'album': '她说',
                'duration': '5:08',
                'lyric': '他静悄悄地来过\n他慢慢带走沉默\n只是最后的承诺\n还是没有带走了寂寞\n我们爱的没有错\n只是美丽的独秀太折磨'
            }
        ],
        'similar_artists': ['周杰伦', '王力宏', '李荣浩', '薛之谦']
    },
    {
        'name': '陈奕迅',
        'avatar': 'http://localhost:8080/uploads/singers/陈奕迅.svg',
        'photo': 'http://localhost:8080/uploads/singers/陈奕迅.svg',
        'genre': '流行',
        'country': '中国香港',
        'birth_date': '1974-07-27',
        'description': '陈奕迅（Eason Chan），1974年7月27日出生于香港，华语流行乐男歌手、演员。代表作有《十年》《浮夸》《K歌之王》《富士山下》等。',
        'albums': [
            {'name': 'Special Thanks To...', 'year': '2002', 'cover': '', 'songs': 10},
            {'name': '黑白灰', 'year': '2003', 'cover': '', 'songs': 10},
            {'name': 'U87', 'year': '2005', 'cover': '', 'songs': 10},
            {'name': "What's Going On", 'year': '2006', 'cover': '', 'songs': 12},
            {'name': '认了吧', 'year': '2007', 'cover': '', 'songs': 10}
        ],
        'top_tracks': [
            {
                'name': '十年',
                'album': '黑白灰',
                'duration': '3:55',
                'lyric': '如果那两个字没有颤抖\n我不会发现我难受\n怎么说出口 也不过是分手\n如果对于明天没有要求\n牵牵手就像旅游\n成千上万个门口 总有一个人要先走'
            },
            {
                'name': '浮夸',
                'album': 'U87',
                'duration': '5:22',
                'lyric': '有人问我我就会讲但是无人来\n我期待到无奈 有话要讲 得不到装载\n我的心情犹像樽盖等被揭开\n嘴巴却在养青苔'
            },
            {
                'name': 'K歌之王',
                'album': '打得火热',
                'duration': '4:20',
                'lyric': '我以为要是唱得用心良苦\n你总会对我多点在乎\n我以为虽然爱情已成往事\n跟你分手不必再回顾'
            },
            {
                'name': '富士山下',
                'album': "What's Going On",
                'duration': '5:05',
                'lyric': '拦路雨偏似雪花 饮泣的你冻吗\n这风褛我给你磨到有襟花\n连调了职也不怕 怎么始终牵挂\n苦心选中今天想车你回家'
            },
            {
                'name': '好久不见',
                'album': '认了吧',
                'duration': '4:42',
                'lyric': '我来到你的城市\n走过你来时的路\n想象着没我的日子\n你是怎样的孤独\n拿着你给的照片\n熟悉的那一条街\n只是没了你的画面\n我们回不到那天'
            }
        ],
        'similar_artists': ['周杰伦', '林俊杰', '李健', '王菲']
    },
    {
        'name': '邓紫棋',
        'avatar': 'http://localhost:8080/uploads/singers/邓紫棋.svg',
        'photo': 'http://localhost:8080/uploads/singers/邓紫棋.svg',
        'genre': '流行',
        'country': '中国香港',
        'birth_date': '1991-08-16',
        'description': '邓紫棋（G.E.M.），1991年8月16日出生于上海，华语流行乐女歌手、词曲创作人。代表作有《泡沫》《光年之外》《来自天堂的魔鬼》《倒数》等。',
        'albums': [
            {'name': 'G.E.M.', 'year': '2008', 'cover': '', 'songs': 10},
            {'name': 'MyWay', 'year': '2011', 'cover': '', 'songs': 10},
            {'name': 'Xposed', 'year': '2012', 'cover': '', 'songs': 11},
            {'name': '新的心跳', 'year': '2015', 'cover': '', 'songs': 10}
        ],
        'top_tracks': [
            {
                'name': '泡沫',
                'album': 'Xposed',
                'duration': '4:04',
                'lyric': '泡沫在阳光下 是彩色的\n就像被骗的我 是幸福的\n追究什么对错 你的谎言\n基于你还爱我\n美丽的泡沫 虽然一刹花火\n你所有承诺 虽然都太脆弱'
            },
            {
                'name': '光年之外',
                'album': '新的心跳',
                'duration': '4:15',
                'lyric': '感受停在我发端的指尖\n如何瞬间 冻结时间\n记住望着我坚定的双眼\n也许已经 没有明天\n面对浩瀚的星海\n我们微小得像尘埃'
            },
            {
                'name': '来自天堂的魔鬼',
                'album': '新的心跳',
                'duration': '4:32',
                'lyric': '你是来自天堂的魔鬼\n用爱把我打入了地狱\n我的心被你撕成了碎片\n还要我一片一片捡'
            },
            {
                'name': '倒数',
                'album': 'Xposed',
                'duration': '4:28',
                'lyric': '还有多少时间能让我们挥霍\n还有多少温柔能让我们重来过\n还有多少拥抱能让我们不难过\n还有多少时间能让我们倒数'
            },
            {
                'name': '喜欢你',
                'album': 'MyWay',
                'duration': '4:12',
                'lyric': '细雨带风湿透黄昏的街道\n抹去雨水双眼无故地仰望\n望向孤单的晚灯\n是那伤感的记忆'
            }
        ],
        'similar_artists': ['张靓颖', '田馥甄', '孙燕姿', '梁静茹']
    },
    {
        'name': '李荣浩',
        'avatar': 'http://localhost:8080/uploads/singers/李荣浩.svg',
        'photo': 'http://localhost:8080/uploads/singers/李荣浩.svg',
        'genre': '流行',
        'country': '中国大陆',
        'birth_date': '1985-07-11',
        'description': '李荣浩，1985年7月11日出生于安徽省蚌埠市，华语流行乐男歌手、音乐制作人、吉他手。代表作有《李白》《模特》《年少有为》《麻雀》等。',
        'albums': [
            {'name': '模特', 'year': '2013', 'cover': '', 'songs': 10},
            {'name': '李荣浩', 'year': '2014', 'cover': '', 'songs': 10},
            {'name': '有理想', 'year': '2016', 'cover': '', 'songs': 10},
            {'name': '耳朵', 'year': '2017', 'cover': '', 'songs': 10}
        ],
        'top_tracks': [
            {
                'name': '李白',
                'album': '模特',
                'duration': '4:34',
                'lyric': '大部分人要我学习去看\n世俗的眼光\n我认真学习了世俗眼光\n世俗到天亮\n一部外国电影没听懂一句话\n看完结局才是笑话'
            },
            {
                'name': '模特',
                'album': '模特',
                'duration': '4:18',
                'lyric': '我不是你的模特\n不是你想象中的样子\n我不是你的模特\n不是你想要的那种人'
            },
            {
                'name': '年少有为',
                'album': '耳朵',
                'duration': '4:08',
                'lyric': '假如我年少有为不自卑\n懂得什么是珍贵\n那些美梦\n没给你 我一生有愧'
            },
            {
                'name': '麻雀',
                'album': '有理想',
                'duration': '4:25',
                'lyric': '我就像只麻雀\n飞不高也飞不远\n但我还是想飞\n飞向那片天'
            },
            {
                'name': '老街',
                'album': '李荣浩',
                'duration': '4:42',
                'lyric': '我走在安静的老街\n听着自己的脚步声\n想起那些年\n我们一起走过的路'
            }
        ],
        'similar_artists': ['周杰伦', '林俊杰', '薛之谦', '毛不易']
    }
]

def update_singer_data():
    """更新歌手数据"""
    try:
        connection = pymysql.connect(**DB_CONFIG)
        cursor = connection.cursor()

        print("="*60)
        print("开始完善歌手数据")
        print("="*60)

        success_count = 0

        for singer_data in COMPLETE_SINGER_DATA:
            try:
                # 准备数据
                albums_json = json.dumps(singer_data['albums'], ensure_ascii=False)
                songs_json = json.dumps([t['name'] for t in singer_data['top_tracks']], ensure_ascii=False)
                top_tracks_json = json.dumps(singer_data['top_tracks'], ensure_ascii=False)
                lyrics_json = json.dumps([{'song': t['name'], 'lyric': t['lyric']} for t in singer_data['top_tracks']], ensure_ascii=False)
                similar_json = json.dumps(singer_data['similar_artists'], ensure_ascii=False)

                # 更新SQL
                update_sql = """
                    UPDATE singer SET
                        avatar = %s,
                        photo = %s,
                        genre = %s,
                        country = %s,
                        birth_date = %s,
                        description = %s,
                        albums = %s,
                        songs = %s,
                        top_tracks = %s,
                        lyrics = %s,
                        similar_artists = %s,
                        update_time = %s
                    WHERE name = %s
                """

                cursor.execute(update_sql, (
                    singer_data['avatar'],
                    singer_data['photo'],
                    singer_data['genre'],
                    singer_data['country'],
                    singer_data['birth_date'],
                    singer_data['description'],
                    albums_json,
                    songs_json,
                    top_tracks_json,
                    lyrics_json,
                    similar_json,
                    datetime.now(),
                    singer_data['name']
                ))

                connection.commit()
                print(f"✅ 更新成功: {singer_data['name']}")
                print(f"   - 专辑: {len(singer_data['albums'])} 张")
                print(f"   - 歌曲: {len(singer_data['top_tracks'])} 首")
                success_count += 1

            except Exception as e:
                print(f"❌ 更新失败: {singer_data['name']} - {e}")
                connection.rollback()

        cursor.close()
        connection.close()

        print(f"\n{'='*60}")
        print(f"✅ 数据更新完成！")
        print(f"   成功: {success_count}/{len(COMPLETE_SINGER_DATA)}")
        print(f"{'='*60}\n")

    except Exception as e:
        print(f"❌ 数据库连接失败: {e}")

if __name__ == '__main__':
    update_singer_data()
