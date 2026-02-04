const { Document, Packer, Paragraph, TextRun, Table, TableRow, TableCell, ImageRun,
        Header, Footer, AlignmentType, PageOrientation, LevelFormat,
        HeadingLevel, BorderStyle, WidthType, ShadingType, VerticalAlign, PageNumber,
        PageBreak } = require('docx');
const fs = require('fs');
const path = require('path');

// 读取markdown文件
const mdContent = fs.readFileSync(path.join(__dirname, '毕业论文.md'), 'utf-8');

// 解析markdown内容
function parseMarkdown(content) {
    const lines = content.split('\n');
    const elements = [];
    let i = 0;
    
    while (i < lines.length) {
        const line = lines[i];
        
        // 跳过空行
        if (line.trim() === '') {
            i++;
            continue;
        }
        
        // 一级标题 ##
        if (line.startsWith('## ') && !line.startsWith('### ')) {
            elements.push({
                type: 'heading1',
                text: line.replace(/^## /, '').trim()
            });
            i++;
            continue;
        }
        
        // 二级标题 ###
        if (line.startsWith('### ') && !line.startsWith('#### ')) {
            elements.push({
                type: 'heading2',
                text: line.replace(/^### /, '').trim()
            });
            i++;
            continue;
        }
        
        // 三级标题 ####
        if (line.startsWith('#### ')) {
            elements.push({
                type: 'heading3',
                text: line.replace(/^#### /, '').trim()
            });
            i++;
            continue;
        }
        
        // 主标题 #
        if (line.startsWith('# ') && !line.startsWith('## ')) {
            elements.push({
                type: 'title',
                text: line.replace(/^# /, '').trim()
            });
            i++;
            continue;
        }
        
        // 图片
        if (line.startsWith('![')) {
            const match = line.match(/!\[(.*?)\]\((.*?)\)/);
            if (match) {
                elements.push({
                    type: 'image',
                    alt: match[1],
                    src: match[2]
                });
            }
            i++;
            continue;
        }
        
        // 图片标题（加粗的图片说明）
        if (line.startsWith('**图')) {
            elements.push({
                type: 'imageCaption',
                text: line.replace(/\*\*/g, '').trim()
            });
            i++;
            continue;
        }
        
        // 分隔线
        if (line.trim() === '---') {
            i++;
            continue;
        }
        
        // 目录标记
        if (line.trim() === '[TOC]') {
            elements.push({ type: 'toc' });
            i++;
            continue;
        }
        
        // 加粗段落标题
        if (line.startsWith('**') && line.endsWith('**')) {
            elements.push({
                type: 'boldParagraph',
                text: line.replace(/\*\*/g, '').trim()
            });
            i++;
            continue;
        }
        
        // 普通段落
        elements.push({
            type: 'paragraph',
            text: line.trim()
        });
        i++;
    }
    
    return elements;
}

// 处理文本中的上标引用
function processTextWithSuperscript(text) {
    const parts = [];
    const regex = /<sup>\[(\d+(?:\]\[?\d*)*)\]<\/sup>/g;
    let lastIndex = 0;
    let match;
    
    while ((match = regex.exec(text)) !== null) {
        // 添加匹配之前的普通文本
        if (match.index > lastIndex) {
            parts.push(new TextRun({
                text: text.substring(lastIndex, match.index),
                font: "SimSun",
                size: 24  // 小四号
            }));
        }
        // 添加上标
        parts.push(new TextRun({
            text: `[${match[1]}]`,
            superScript: true,
            font: "Times New Roman",
            size: 24
        }));
        lastIndex = regex.lastIndex;
    }
    
    // 添加剩余文本
    if (lastIndex < text.length) {
        parts.push(new TextRun({
            text: text.substring(lastIndex),
            font: "SimSun",
            size: 24
        }));
    }
    
    return parts.length > 0 ? parts : [new TextRun({ text, font: "SimSun", size: 24 })];
}

// 创建文档
async function createDocument() {
    const elements = parseMarkdown(mdContent);
    const children = [];
    
    for (const el of elements) {
        switch (el.type) {
            case 'title':
                children.push(new Paragraph({
                    alignment: AlignmentType.CENTER,
                    spacing: { before: 240, after: 240 },
                    children: [new TextRun({
                        text: el.text,
                        bold: true,
                        font: "SimSun",
                        size: 44  // 二号
                    })]
                }));
                break;
                
            case 'heading1':
                children.push(new Paragraph({
                    heading: HeadingLevel.HEADING_1,
                    alignment: AlignmentType.CENTER,
                    spacing: { before: 156, after: 156 },  // 段前段后0.5行
                    children: [new TextRun({
                        text: el.text,
                        bold: true,
                        font: "SimSun",
                        size: 32  // 三号
                    })]
                }));
                break;
                
            case 'heading2':
                children.push(new Paragraph({
                    heading: HeadingLevel.HEADING_2,
                    alignment: AlignmentType.JUSTIFIED,
                    spacing: { before: 0, after: 0 },
                    children: [new TextRun({
                        text: el.text,
                        bold: true,
                        font: "SimSun",
                        size: 28  // 四号
                    })]
                }));
                break;
                
            case 'heading3':
                children.push(new Paragraph({
                    heading: HeadingLevel.HEADING_3,
                    alignment: AlignmentType.JUSTIFIED,
                    spacing: { before: 0, after: 0 },
                    children: [new TextRun({
                        text: el.text,
                        bold: true,
                        font: "SimSun",
                        size: 24  // 小四号
                    })]
                }));
                break;
                
            case 'boldParagraph':
                children.push(new Paragraph({
                    alignment: AlignmentType.JUSTIFIED,
                    spacing: { before: 120, after: 120 },
                    children: [new TextRun({
                        text: el.text,
                        bold: true,
                        font: "SimSun",
                        size: 24
                    })]
                }));
                break;
                
            case 'image':
                try {
                    const imgPath = path.join(__dirname, el.src);
                    if (fs.existsSync(imgPath)) {
                        const imgData = fs.readFileSync(imgPath);
                        const ext = path.extname(el.src).toLowerCase().replace('.', '');
                        children.push(new Paragraph({
                            alignment: AlignmentType.CENTER,
                            spacing: { before: 120, after: 120 },
                            children: [new ImageRun({
                                type: ext === 'jpg' ? 'jpeg' : ext,
                                data: imgData,
                                transformation: { width: 450, height: 300 },
                                altText: { title: el.alt, description: el.alt, name: el.alt }
                            })]
                        }));
                    }
                } catch (e) {
                    console.log(`跳过图片: ${el.src}`);
                }
                break;
                
            case 'imageCaption':
                children.push(new Paragraph({
                    alignment: AlignmentType.CENTER,
                    spacing: { before: 78, after: 78 },
                    children: [new TextRun({
                        text: el.text,
                        bold: true,
                        font: "SimSun",
                        size: 21  // 五号
                    })]
                }));
                break;
                
            case 'toc':
                children.push(new Paragraph({
                    alignment: AlignmentType.CENTER,
                    spacing: { before: 240, after: 240 },
                    children: [new TextRun({
                        text: "目  录",
                        bold: true,
                        font: "SimSun",
                        size: 32
                    })]
                }));
                children.push(new Paragraph({
                    children: [new TextRun({
                        text: "（目录由Word自动生成，请在Word中更新域）",
                        font: "SimSun",
                        size: 21,
                        italics: true
                    })]
                }));
                break;
                
            case 'paragraph':
            default:
                if (el.text && el.text.trim()) {
                    children.push(new Paragraph({
                        alignment: AlignmentType.JUSTIFIED,
                        indent: { firstLine: 480 },  // 首行缩进2字符
                        spacing: { line: 360 },  // 1.5倍行距
                        children: processTextWithSuperscript(el.text)
                    }));
                }
                break;
        }
    }
    
    const doc = new Document({
        styles: {
            default: {
                document: {
                    run: { font: "SimSun", size: 24 }
                }
            },
            paragraphStyles: [
                {
                    id: "Heading1",
                    name: "Heading 1",
                    basedOn: "Normal",
                    next: "Normal",
                    quickFormat: true,
                    run: { size: 32, bold: true, font: "SimSun" },
                    paragraph: { spacing: { before: 156, after: 156 }, alignment: AlignmentType.CENTER, outlineLevel: 0 }
                },
                {
                    id: "Heading2",
                    name: "Heading 2",
                    basedOn: "Normal",
                    next: "Normal",
                    quickFormat: true,
                    run: { size: 28, bold: true, font: "SimSun" },
                    paragraph: { spacing: { before: 0, after: 0 }, outlineLevel: 1 }
                },
                {
                    id: "Heading3",
                    name: "Heading 3",
                    basedOn: "Normal",
                    next: "Normal",
                    quickFormat: true,
                    run: { size: 24, bold: true, font: "SimSun" },
                    paragraph: { spacing: { before: 0, after: 0 }, outlineLevel: 2 }
                }
            ]
        },
        sections: [{
            properties: {
                page: {
                    margin: { top: 1440, right: 1440, bottom: 1440, left: 1440 },
                    size: { orientation: PageOrientation.PORTRAIT }
                }
            },
            headers: {
                default: new Header({
                    children: [new Paragraph({
                        alignment: AlignmentType.CENTER,
                        children: [new TextRun({
                            text: "基于Web的歌手推荐系统的设计与实现",
                            font: "SimSun",
                            size: 18
                        })]
                    })]
                })
            },
            footers: {
                default: new Footer({
                    children: [new Paragraph({
                        alignment: AlignmentType.CENTER,
                        children: [
                            new TextRun({ text: "第 ", font: "Times New Roman", size: 18 }),
                            new TextRun({ children: [PageNumber.CURRENT], font: "Times New Roman", size: 18 }),
                            new TextRun({ text: " 页 共 ", font: "Times New Roman", size: 18 }),
                            new TextRun({ children: [PageNumber.TOTAL_PAGES], font: "Times New Roman", size: 18 }),
                            new TextRun({ text: " 页", font: "Times New Roman", size: 18 })
                        ]
                    })]
                })
            },
            children: children
        }]
    });
    
    const buffer = await Packer.toBuffer(doc);
    fs.writeFileSync(path.join(__dirname, '毕业论文.docx'), buffer);
    console.log('文档已生成: 毕业论文.docx');
}

createDocument().catch(console.error);
