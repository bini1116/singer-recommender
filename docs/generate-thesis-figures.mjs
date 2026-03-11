import fs from 'fs';
import path from 'path';
import { execFileSync } from 'child_process';

const root = path.resolve(process.cwd(), 'docs', 'figures');

const palette = {
  bg: '#ffffff',
  ink: '#111111',
  muted: '#333333',
  line: '#111111',
  blue: '#ffffff',
  blueDark: '#111111',
  green: '#ffffff',
  greenDark: '#111111',
  amber: '#ffffff',
  amberDark: '#111111',
  rose: '#ffffff',
  roseDark: '#111111',
  slate: '#ffffff',
  purple: '#ffffff',
  purpleDark: '#111111',
  teal: '#ffffff',
  tealDark: '#111111',
  white: '#ffffff',
};

function escapeXml(value) {
  return String(value)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&apos;');
}

function charUnits(value) {
  let total = 0;
  for (const ch of String(value)) {
    total += /[\x00-\x7F]/.test(ch) ? 0.55 : 1;
  }
  return total;
}

function wrapLine(value, maxUnits) {
  const text = String(value);
  if (!text) {
    return [''];
  }
  const lines = [];
  let current = '';
  let units = 0;
  for (const ch of text) {
    const next = /[\x00-\x7F]/.test(ch) ? 0.55 : 1;
    if (current && units + next > maxUnits) {
      lines.push(current);
      current = ch;
      units = next;
      continue;
    }
    current += ch;
    units += next;
  }
  if (current) {
    lines.push(current);
  }
  return lines;
}

function svgDoc(width, height, content) {
  return `<?xml version="1.0" encoding="UTF-8"?>
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${width} ${height}">
  <defs>
    <marker id="arrow" markerWidth="10" markerHeight="10" refX="9" refY="5" orient="auto" markerUnits="strokeWidth">
      <path d="M0,0 L10,5 L0,10 z" fill="${palette.line}" />
    </marker>
  </defs>
  <rect width="${width}" height="${height}" fill="${palette.bg}" />
  ${content}
</svg>`;
}

function text(x, y, value, opts = {}) {
  const {
    size = 18,
    weight = 500,
    fill = palette.ink,
    anchor = 'start',
    family = 'PingFang SC, Microsoft YaHei, Arial, sans-serif',
  } = opts;
  return `<text x="${x}" y="${y}" font-family="${family}" font-size="${size}" font-weight="${weight}" text-anchor="${anchor}" fill="${fill}">${escapeXml(value)}</text>`;
}

function multiText(x, y, lines, opts = {}) {
  const {
    size = 16,
    weight = 400,
    fill = palette.ink,
    anchor = 'start',
    lineHeight = size + 8,
    family = 'PingFang SC, Microsoft YaHei, Arial, sans-serif',
  } = opts;
  const tspans = lines
    .map((line, index) => `<tspan x="${x}" dy="${index === 0 ? 0 : lineHeight}">${escapeXml(line)}</tspan>`)
    .join('');
  return `<text x="${x}" y="${y}" font-family="${family}" font-size="${size}" font-weight="${weight}" text-anchor="${anchor}" fill="${fill}">${tspans}</text>`;
}

function box(x, y, w, h, opts = {}) {
  const {
    fill = palette.white,
    stroke = palette.line,
    radius = 0,
    title = '',
    lines = [],
    titleColor = palette.ink,
    bodyColor = palette.muted,
    titleSize = 20,
    bodySize = 14,
  } = opts;
  const titleLines = title
    ? wrapLine(title, Math.max(8, (w - 36) / (titleSize * 0.72)))
    : [];
  const titleLineHeight = titleSize + 6;
  const dividerY = titleLines.length ? y + 18 + titleLines.length * titleLineHeight : null;
  const wrappedBody = lines.flatMap((lineValue) =>
    wrapLine(lineValue, Math.max(8, (w - 36) / (bodySize * 0.78))),
  );
  const titleBlock = titleLines.length
    ? multiText(x + 18, y + 30, titleLines, {
        size: titleSize,
        weight: 700,
        fill: titleColor,
        lineHeight: titleLineHeight,
      })
    : '';
  const bodyBlock = wrappedBody.length
    ? multiText(x + 18, dividerY ? dividerY + 28 : y + 34, wrappedBody, {
        size: bodySize,
        fill: bodyColor,
        lineHeight: bodySize + 8,
      })
    : '';
  return `
  <rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${radius}" fill="${fill}" stroke="${stroke}" stroke-width="2"/>
  ${dividerY ? `<line x1="${x}" y1="${dividerY}" x2="${x + w}" y2="${dividerY}" stroke="${stroke}" stroke-width="1.5"/>` : ''}
  ${titleBlock}
  ${bodyBlock}`;
}

function pill(x, y, w, h, label, fill, stroke, opts = {}) {
  const { size = 16, weight = 700, color = palette.ink } = opts;
  return `
  <rect x="${x}" y="${y}" width="${w}" height="${h}" fill="${fill}" stroke="${stroke}" stroke-width="2"/>
  ${text(x + w / 2, y + h / 2 + 6, label, { size, weight, fill: color, anchor: 'middle' })}`;
}

function ellipseNode(x, y, w, h, label, fill, stroke, size = 15) {
  return `
  <ellipse cx="${x}" cy="${y}" rx="${w / 2}" ry="${h / 2}" fill="${fill}" stroke="${stroke}" stroke-width="2"/>
  ${multiText(x, y + 5 - (label.length > 10 ? 8 : 0), Array.isArray(label) ? label : [label], { size, weight: 600, anchor: 'middle', fill: palette.ink, lineHeight: size + 4 })}`;
}

function line(x1, y1, x2, y2, opts = {}) {
  const {
    stroke = palette.line,
    width = 3,
    dashed = false,
    arrow = false,
  } = opts;
  return `<line x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" stroke="${stroke}" stroke-width="${width}" ${dashed ? 'stroke-dasharray="10 8"' : ''} ${arrow ? 'marker-end="url(#arrow)"' : ''} />`;
}

function polyline(points, opts = {}) {
  const {
    stroke = palette.line,
    width = 3,
    dashed = false,
    arrow = false,
    fill = 'none',
  } = opts;
  return `<polyline points="${points}" fill="${fill}" stroke="${stroke}" stroke-width="${width}" ${dashed ? 'stroke-dasharray="10 8"' : ''} ${arrow ? 'marker-end="url(#arrow)"' : ''} />`;
}

function actor(x, y, label, fill, stroke) {
  return `
  <circle cx="${x}" cy="${y}" r="18" fill="${fill}" stroke="${stroke}" stroke-width="2"/>
  <line x1="${x}" y1="${y + 18}" x2="${x}" y2="${y + 64}" stroke="${stroke}" stroke-width="3"/>
  <line x1="${x - 28}" y1="${y + 34}" x2="${x + 28}" y2="${y + 34}" stroke="${stroke}" stroke-width="3"/>
  <line x1="${x}" y1="${y + 64}" x2="${x - 24}" y2="${y + 98}" stroke="${stroke}" stroke-width="3"/>
  <line x1="${x}" y1="${y + 64}" x2="${x + 24}" y2="${y + 98}" stroke="${stroke}" stroke-width="3"/>
  ${text(x, y + 126, label, { size: 18, weight: 700, anchor: 'middle', fill: stroke })}`;
}

function sectionTitle(value) {
  return text(640, 40, value, { size: 28, weight: 800, anchor: 'middle', fill: palette.ink });
}

function umlNode(x, y, w, h, stereotype, title, lines = [], opts = {}) {
  return box(x, y, w, h, {
    fill: palette.white,
    stroke: palette.line,
    title: `${stereotype} ${title}`,
    lines,
    titleColor: palette.ink,
    bodyColor: palette.ink,
    ...opts,
  });
}

function writeFigure(name, width, height, content) {
  const svg = svgDoc(width, height, content);
  const svgPath = path.join(root, `${name}.svg`);
  const pngPath = path.join(root, `${name}.png`);
  fs.writeFileSync(svgPath, svg, 'utf8');
  execFileSync('rsvg-convert', ['-w', String(width * 2), '-h', String(height * 2), '-o', pngPath, svgPath], {
    stdio: 'inherit',
  });
}

function useCaseFigure() {
  return [
    sectionTitle('图2-1 系统用例图'),
    `<rect x="220" y="90" width="900" height="620" rx="30" fill="${palette.white}" stroke="${palette.line}" stroke-width="3"/>`,
    text(670, 125, '歌手推荐系统', { size: 24, weight: 800, anchor: 'middle', fill: palette.ink }),
    actor(100, 180, '访客', palette.blue, palette.blueDark),
    actor(100, 390, '注册用户', palette.green, palette.greenDark),
    actor(1240, 390, '管理员', palette.rose, palette.roseDark),
    ellipseNode(410, 180, 170, 58, '浏览首页', palette.blue, palette.blueDark),
    ellipseNode(620, 180, 190, 58, '查看歌手列表', palette.blue, palette.blueDark),
    ellipseNode(850, 180, 190, 58, '查看歌手详情', palette.blue, palette.blueDark),
    ellipseNode(1060, 180, 160, 58, '音乐推荐实验', palette.blue, palette.blueDark),
    ellipseNode(410, 310, 170, 58, '注册 / 登录', palette.green, palette.greenDark),
    ellipseNode(640, 310, 180, 58, '收藏歌手', palette.green, palette.greenDark),
    ellipseNode(860, 310, 180, 58, '提交评论', palette.green, palette.greenDark),
    ellipseNode(1060, 310, 190, 58, '建立偏好', palette.green, palette.greenDark),
    ellipseNode(410, 460, 210, 58, '个性化推荐', palette.purple, palette.purpleDark),
    ellipseNode(640, 460, 190, 58, '管理个人资料', palette.green, palette.greenDark),
    ellipseNode(880, 460, 220, 58, '查看我的收藏 / 评论', palette.green, palette.greenDark),
    ellipseNode(500, 610, 190, 58, '用户状态管理', palette.rose, palette.roseDark),
    ellipseNode(740, 610, 190, 58, '歌手资料维护', palette.rose, palette.roseDark),
    ellipseNode(970, 610, 210, 58, '推荐配置与日志', palette.rose, palette.roseDark),
    ellipseNode(1140, 610, 190, 58, '歌手资料同步', palette.rose, palette.roseDark),
    line(130, 180, 325, 180),
    line(130, 180, 525, 180),
    line(130, 180, 755, 180),
    line(130, 180, 980, 180),
    line(130, 390, 325, 310),
    line(130, 390, 550, 310),
    line(130, 390, 770, 310),
    line(130, 390, 970, 310),
    line(130, 390, 305, 460),
    line(130, 390, 540, 460),
    line(130, 390, 770, 460),
    line(1210, 390, 595, 610),
    line(1210, 390, 835, 610),
    line(1210, 390, 1070, 610),
    line(1210, 390, 1180, 610),
    line(100, 300, 100, 336, { stroke: palette.greenDark, width: 2 }),
    line(100, 510, 100, 546, { stroke: palette.roseDark, width: 2 }),
  ].join('\n');
}

function functionModulesFigure() {
  return [
    sectionTitle('图2-2 系统功能模块图'),
    umlNode(500, 80, 280, 60, '<<system>>', '歌手推荐系统'),
    umlNode(70, 200, 220, 210, '<<package>>', '公共浏览模块', ['首页与热门歌手', '歌手列表、搜索、筛选', '歌手详情页', '音乐推荐实验页']),
    umlNode(330, 200, 220, 210, '<<package>>', '用户互动模块', ['注册 / 登录 / 续期', '收藏与评论', '个人资料与密码修改', '偏好建立']),
    umlNode(590, 200, 220, 210, '<<package>>', '推荐模块', ['热门推荐', '个性化推荐', '相似歌手', 'CF / CB / Hybrid']),
    umlNode(850, 200, 220, 210, '<<package>>', '管理后台模块', ['用户治理', '评论审核', '歌手维护', '推荐配置与日志']),
    umlNode(460, 470, 220, 180, '<<package>>', '数据接入模块', ['MusicBrainz 搜索与预览', 'TheAudioDB / Last.fm 资料整合', 'CSV / XLSX 批量导入', '缺失作品异步补全']),
    line(640, 140, 180, 200, { arrow: true }),
    line(640, 140, 440, 200, { arrow: true }),
    line(640, 140, 700, 200, { arrow: true }),
    line(640, 140, 960, 200, { arrow: true }),
    line(640, 140, 570, 470, { arrow: true }),
    text(640, 690, '五个模块共同支撑“浏览 - 互动 - 推荐 - 治理 - 接入”的完整链路', { size: 18, weight: 600, anchor: 'middle', fill: palette.muted }),
  ].join('\n');
}

function systemArchitectureFigure() {
  return [
    sectionTitle('图3-1 系统总体架构图'),
    umlNode(80, 90, 1160, 110, '<<layer>>', '表示层 / 浏览器', ['Vue 3 页面、Pinia 状态、Vue Router 路由、Element Plus 组件', '访客页面：首页、歌手列表、歌手详情、音乐推荐实验', '登录后页面：推荐、偏好设置、个人中心、管理员后台']),
    umlNode(80, 250, 1160, 120, '<<layer>>', '接入层 / Nginx + /api 统一入口', ['静态资源分发', '将 /api、/uploads、/avatar 反向代理到后端', '对前端屏蔽后端容器内部端口']),
    umlNode(80, 420, 760, 220, '<<layer>>', '业务层 / Spring Boot 2.7.18', ['认证与用户：注册、登录、续期、资料维护、密码修改', '歌手与互动：列表、详情、收藏、评论、偏好建立', '推荐：Hot、Personalized、Similar、CF、CB、Hybrid', '管理：用户治理、评论审核、歌手维护、同步预览、批量导入、推荐配置']),
    umlNode(890, 420, 350, 100, '<<external>>', '外部数据源', ['MusicBrainz、TheAudioDB、Last.fm', '由管理员同步中心调用']),
    umlNode(890, 540, 350, 100, '<<database>>', '数据与文件层', ['MySQL：user / singer / review / favorite / track', 'uploads 卷挂载、静态头像资源']),
    line(660, 200, 660, 250, { arrow: true }),
    line(660, 370, 660, 420, { arrow: true }),
    line(840, 530, 890, 470, { arrow: true }),
    line(840, 580, 890, 590, { arrow: true }),
  ].join('\n');
}

function frontendStructureFigure() {
  return [
    sectionTitle('图3-3 前端项目结构图'),
    umlNode(70, 90, 1160, 620, '<<package>>', 'frontend/src'),
    umlNode(110, 150, 300, 210, '<<package>>', 'views/', ['Layout.vue', 'Home.vue', 'Singers.vue', 'SingerDetail.vue', 'Recommend.vue', 'MusicRecommend.vue', 'PreferenceSetup.vue', 'Profile.vue', 'Admin.vue', 'Login.vue 等'], { bodySize: 12 }),
    umlNode(450, 150, 300, 150, '<<package>>', 'components/', ['HomeFloatingDeck.vue', 'AdminRecommendCenter.vue', 'AdminSingerSyncCenter.vue'], { bodySize: 12 }),
    umlNode(790, 150, 300, 190, '<<package>>', 'api/', ['auth.js', 'singer.js', 'review.js', 'favorite.js', 'recommend.js', 'admin.js', 'user.js', 'upload.js 等'], { bodySize: 12 }),
    umlNode(110, 360, 300, 120, '<<package>>', 'stores/', ['user.js：登录态、用户信息、偏好状态']),
    umlNode(450, 360, 300, 120, '<<package>>', 'router/', ['index.js：路由定义、标题配置、鉴权守卫'], { bodySize: 12 }),
    umlNode(790, 360, 300, 120, '<<package>>', 'utils/', ['request.js：Axios 实例、统一拦截器'], { bodySize: 12 }),
    umlNode(470, 540, 360, 80, '<<rule>>', '协同约束', ['页面、状态、接口、路由统一围绕 /api 约定协同']),
  ].join('\n');
}

function backendStructureFigure() {
  return [
    sectionTitle('图3-4 后端项目结构图'),
    umlNode(90, 90, 1100, 120, '<<package>>', 'controller/', ['AuthController、UserController、SingerController、ReviewController', 'FavoriteController、RecommendController、MusicController', 'AdminController、UploadController、AvatarController、UserPreferenceController'], { bodySize: 12 }),
    umlNode(90, 240, 1100, 120, '<<package>>', 'service/impl', ['UserServiceImpl、SingerServiceImpl、ReviewServiceImpl、FavoriteServiceImpl', 'RecommendServiceImpl、AdminRecommendServiceImpl', 'AdminSingerSyncServiceImpl、MusicRecommendServiceImpl'], { bodySize: 12 }),
    umlNode(90, 400, 520, 170, '<<package>>', 'mapper + entity', ['核心实体：User、Singer、Review、Favorite、Track', '映射层：UserMapper、SingerMapper、ReviewMapper', 'FavoriteMapper、TrackMapper 等'], { bodySize: 12 }),
    umlNode(670, 400, 520, 170, '<<package>>', 'config + interceptor + util', ['WebMvcConfig、RecommendProperties、MyBatis-Plus 配置', 'AuthInterceptor 统一鉴权', 'JwtUtil、RecommendAlgorithm、ExternalMusicApiClient'], { bodySize: 12 }),
    line(640, 200, 640, 240, { arrow: true }),
    line(640, 360, 350, 400, { arrow: true }),
    line(640, 360, 930, 400, { arrow: true }),
    pill(400, 620, 500, 56, '控制器编排请求，服务层封装业务，Mapper 与配置层提供支撑', palette.slate, palette.line, { size: 20 }),
  ].join('\n');
}

function databaseFigure() {
  return [
    sectionTitle('图3-2 数据库E-R图'),
    umlNode(80, 120, 240, 170, '<<entity>>', 'user', ['id, username, password, email', 'avatar, role, status', 'create_time, update_time']),
    umlNode(950, 120, 270, 230, '<<entity>>', 'singer', ['id, name, genre, country', 'avatar, photo, description, birth_date', 'favorite_count, avg_rating, view_count', 'netease_url, netease_id', 'albums, songs, status'], { bodySize: 12 }),
    umlNode(360, 420, 280, 150, '<<entity>>', 'review', ['id, user_id, singer_id', 'rating, content, status', '唯一键：(user_id, singer_id)'], { bodySize: 12 }),
    umlNode(700, 420, 280, 150, '<<entity>>', 'favorite', ['id, user_id, singer_id', 'create_time', '唯一键：(user_id, singer_id)'], { bodySize: 12 }),
    umlNode(80, 500, 240, 160, '<<entity>>', 'track', ['歌曲基本信息', 'tempo, energy, danceability', 'valence, acousticness 等'], { bodySize: 12 }),
    umlNode(950, 500, 270, 140, '<<entity>>', 'user_music_preference', ['平均音频特征值', 'favorite_genres', '当前为预留结构'], { titleSize: 16, bodySize: 12 }),
    line(320, 205, 380, 460, { arrow: true }),
    line(320, 205, 690, 460, { arrow: true }),
    line(980, 225, 640, 460, { arrow: true }),
    line(980, 225, 950, 470, { arrow: true }),
    line(320, 570, 980, 570, { dashed: true, arrow: true, stroke: palette.tealDark }),
    text(470, 390, '1:N', { size: 16, weight: 700, fill: palette.blueDark }),
    text(760, 390, '1:N', { size: 16, weight: 700, fill: palette.greenDark }),
    text(650, 548, '歌曲推荐实验链路', { size: 18, weight: 700, anchor: 'middle', fill: palette.tealDark }),
  ].join('\n');
}

function loginSequenceFigure() {
  return [
    sectionTitle('图4-1 用户登录时序图'),
    umlNode(70, 80, 200, 60, '<<actor>>', '用户'),
    umlNode(370, 80, 200, 60, '<<boundary>>', '前端页面'),
    umlNode(670, 80, 240, 60, '<<control>>', '认证服务'),
    umlNode(1030, 80, 180, 60, '<<entity>>', '数据库'),
    line(190, 160, 190, 690, { dashed: true, width: 2 }),
    line(480, 160, 480, 690, { dashed: true, width: 2 }),
    line(810, 160, 810, 690, { dashed: true, width: 2 }),
    line(1150, 160, 1150, 690, { dashed: true, width: 2 }),
    line(190, 210, 480, 210, { arrow: true }),
    text(335, 198, '1. 输入用户名和密码', { size: 16, weight: 600, anchor: 'middle' }),
    line(480, 270, 810, 270, { arrow: true }),
    text(645, 258, '2. POST /api/auth/login', { size: 16, weight: 600, anchor: 'middle' }),
    line(810, 330, 1150, 330, { arrow: true }),
    text(980, 318, '3. 查询用户并读取密码哈希', { size: 16, weight: 600, anchor: 'middle' }),
    line(1150, 390, 810, 390, { dashed: true, arrow: true }),
    text(980, 378, '4. 返回用户记录', { size: 16, weight: 600, anchor: 'middle' }),
    umlNode(650, 430, 280, 140, '<<note>>', '服务端处理', ['BCrypt 校验密码', 'JwtUtil 生成 HS512 Token', '返回 { token, user }'], { bodySize: 13 }),
    line(810, 580, 480, 580, { dashed: true, arrow: true }),
    text(645, 568, '5. 返回登录成功响应', { size: 16, weight: 600, anchor: 'middle' }),
    umlNode(330, 610, 260, 110, '<<note>>', '前端落地', ['写入 localStorage', '更新 Pinia 用户状态'], { bodySize: 13 }),
  ].join('\n');
}

function permissionFigure() {
  return [
    sectionTitle('图4-2 权限模型图'),
    umlNode(90, 120, 300, 470, '<<role>>', '访客', ['首页、歌手列表、歌手详情', '音乐推荐实验页', '不能访问 /recommend、/profile、/admin']),
    umlNode(490, 120, 300, 470, '<<role>>', '注册用户', ['收藏、评论、偏好设置', '个性化推荐、混合推荐', '个人资料与密码修改', '前端依赖 requireAuth，后端依赖 AuthInterceptor']),
    umlNode(890, 120, 300, 470, '<<role>>', '管理员', ['用户状态管理', '评论审核', '歌手维护', '推荐配置、日志、批量刷新', '歌手资料同步与批量导入']),
    line(390, 355, 490, 355, { arrow: true }),
    line(790, 355, 890, 355, { arrow: true }),
    umlNode(360, 640, 560, 70, '<<constraint>>', '权限边界', ['前端路由守卫负责提示与跳转，后端请求属性校验负责最终收口']),
  ].join('\n');
}

function recommendFigure() {
  return [
    sectionTitle('图4-3 推荐算法流程图'),
    umlNode(540, 80, 220, 60, '<<entry>>', '请求进入推荐模块'),
    umlNode(70, 180, 240, 150, '<<activity>>', '热门推荐', ['按 favorite_count DESC', '再按 avg_rating DESC', '适合访客与冷启动']),
    umlNode(350, 180, 240, 150, '<<activity>>', '基础个性化', ['统计收藏歌手主流派', '推荐同流派未收藏歌手', '不足时补热门']),
    umlNode(630, 180, 240, 170, '<<activity>>', '协同过滤 CF', ['收藏 + 评论构造用户行为', '余弦相似度 + Jaccard', '90 天半衰期时间权重']),
    umlNode(910, 180, 240, 170, '<<activity>>', '内容推荐 CB', ['流派 0.4 + 国家 0.2', '年代 0.2 + 评分 0.2', '内容分 0.6 + 质量分 0.4']),
    umlNode(490, 420, 320, 170, '<<activity>>', '混合推荐 HYBRID', ['读取配置：hybridCf=0.6, hybridCb=0.4', '合并 CF 与 CB 结果', '按流派重排，maxPerGenre=3', '输出 recommendReason / evidence']),
    umlNode(70, 420, 240, 130, '<<activity>>', '相似歌手', ['按当前歌手 genre 过滤', '按评分和收藏数排序']),
    line(650, 134, 190, 180, { arrow: true }),
    line(650, 134, 470, 180, { arrow: true }),
    line(650, 134, 750, 180, { arrow: true }),
    line(650, 134, 1030, 180, { arrow: true }),
    line(750, 350, 650, 420, { arrow: true }),
    line(1030, 350, 700, 420, { arrow: true }),
    line(470, 330, 580, 420, { dashed: true, arrow: true }),
    line(190, 330, 190, 420, { dashed: true, arrow: true }),
  ].join('\n');
}

function deployFigure() {
  return [
    sectionTitle('图5-1 系统部署流程图'),
    umlNode(110, 140, 140, 70, '<<artifact>>', '仓库'),
    umlNode(320, 90, 330, 180, '<<node>>', 'Docker Compose', ['docker compose up -d', '统一拉起数据库、后端、前端', '初始化 SQL 脚本由数据库容器导入'], { bodySize: 13 }),
    umlNode(760, 80, 180, 130, '<<node>>', '数据库容器', ['MySQL 8.0', '导入初始化脚本'], { bodySize: 13 }),
    umlNode(980, 80, 180, 130, '<<node>>', '后端容器', ['Spring Boot', '8080 容器端口', 'uploads 卷挂载'], { bodySize: 13 }),
    umlNode(1200, 80, 180, 130, '<<node>>', '前端容器', ['Nginx', '宿主机 8082 -> 容器 80', '代理 /api /uploads'], { bodySize: 12 }),
    umlNode(760, 300, 620, 150, '<<runtime>>', '运行结果', ['浏览器访问 http://127.0.0.1:8082', '首页、歌手列表、推荐、后台页面统一由前端入口承载', '前端通过 /api 与后端交互，后端与数据库、外部数据源交互'], { bodySize: 13 }),
    umlNode(320, 340, 330, 130, '<<alternative>>', '补充路径', ['也可按传统方式部署：前端静态文件 + 后端 JAR + 独立 MySQL', '但答辩与演示场景中 Docker 更稳定'], { bodySize: 13 }),
    line(300, 167, 360, 167, { arrow: true }),
    line(660, 150, 760, 140, { arrow: true }),
    line(660, 175, 980, 140, { arrow: true }),
    line(660, 200, 1200, 140, { arrow: true }),
    line(1070, 210, 1070, 300, { arrow: true }),
    line(510, 260, 510, 330, { dashed: true, arrow: true }),
  ].join('\n');
}

fs.mkdirSync(root, { recursive: true });

writeFigure('use-case-diagram', 1280, 760, useCaseFigure());
writeFigure('function-modules', 1280, 760, functionModulesFigure());
writeFigure('system-architecture', 1320, 760, systemArchitectureFigure());
writeFigure('frontend-structure', 1280, 760, frontendStructureFigure());
writeFigure('backend-structure', 1280, 760, backendStructureFigure());
writeFigure('database-er', 1280, 760, databaseFigure());
writeFigure('seq-login', 1280, 760, loginSequenceFigure());
writeFigure('permission-model', 1280, 760, permissionFigure());
writeFigure('recommend-algorithm', 1220, 700, recommendFigure());
writeFigure('deploy-pipeline', 1440, 760, deployFigure());

console.log('thesis figures regenerated');
