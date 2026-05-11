/**
 * 生成广西农商行校招抖音文案Word文档
 * 使用docx库创建格式化的Word文档
 */

const { Document, Packer, Paragraph, TextRun, HeadingLevel } = require('docx');
const fs = require('fs');

// 抖音文案内容
const content = `🎓 正在找工作的小伙伴们，看过来啦！

广西农商行2024校招来啦📢 稳定编制、六险二金、福利超nice～

别让信息差拖后腿！备考资料已经帮你们整理好了👇

✨ 历年真题合集
✨ 高频考点总结
✨ 面试技巧指南
✨ 笔试备考资料

👉 戳左下角「立即领取」

考得好不如选得对，有想法的宝子们赶紧冲！🏃‍♂️💨

#广西农商行校招 #广西农商行笔试 #银行招聘 #应届生求职 #银行备考资料 #国企招聘 #找工作`;

// 创建文档
const doc = new Document({
  sections: [{
    properties: {},
    children: [
      // 标题
      new Paragraph({
        text: "广西农商行校招抖音文案",
        heading: HeadingLevel.TITLE,
        alignment: 'center',
        spacing: {
          after: 400,
        },
      }),

      // 内容说明
      new Paragraph({
        children: [
          new TextRun({
            text: "📌 内容主题：",
            bold: true,
          }),
          new TextRun({
            text: "#广西农商行校招 #广西农商行笔试资料",
          }),
        ],
        spacing: {
          after: 200,
        },
      }),

      new Paragraph({
        children: [
          new TextRun({
            text: "🎯 目标用户：",
            bold: true,
          }),
          new TextRun({
            text: "所有群体",
          }),
        ],
        spacing: {
          after: 200,
        },
      }),

      new Paragraph({
        children: [
          new TextRun({
            text: "📝 发布目的：",
            bold: true,
          }),
          new TextRun({
            text: "种草和分享",
          }),
        ],
        spacing: {
          after: 200,
        },
      }),

      new Paragraph({
        children: [
          new TextRun({
            text: "🎨 风格要求：",
            bold: true,
          }),
          new TextRun({
            text: "温馨且专业",
          }),
        ],
        spacing: {
          after: 400,
        },
      }),

      // 分隔线
      new Paragraph({
        text: "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━",
        alignment: 'center',
        spacing: {
          after: 400,
        },
      }),

      // 文案正文
      new Paragraph({
        text: content,
        spacing: {
          after: 200,
          line: 360, // 1.5倍行距
        },
      }),

      // 分隔线
      new Paragraph({
        text: "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━",
        alignment: 'center',
        spacing: {
          before: 200,
          after: 400,
        },
      }),

      // 附加说明
      new Paragraph({
        children: [
          new TextRun({
            text: "📋 使用说明：",
            bold: true,
            color: "666666",
          }),
        ],
        spacing: {
          after: 100,
        },
      }),

      new Paragraph({
        children: [
          new TextRun({
            text: "1. 可直接复制文案到抖音发布",
            color: "666666",
          }),
        ],
        spacing: {
          after: 50,
        },
      }),

      new Paragraph({
        children: [
          new TextRun({
            text: "2. 建议配合相关图片或视频素材使用",
            color: "666666",
          }),
        ],
        spacing: {
          after: 50,
        },
      }),

      new Paragraph({
        children: [
          new TextRun({
            text: "3. 可根据实际情况微调文案内容",
            color: "666666",
          }),
        ],
        spacing: {
          after: 50,
        },
      }),

      // 生成日期
      new Paragraph({
        children: [
          new TextRun({
            text: `📅 生成日期：${new Date().toLocaleDateString('zh-CN')}`,
            color: "999999",
            size: 20,
          }),
        ],
        alignment: 'right',
        spacing: {
          before: 400,
        },
      }),
    ],
  }],
});

// 生成Word文档
async function generateDoc() {
  try {
    const buffer = await Packer.toBuffer(doc);
    const fileName = '广西农商行校招抖音文案.docx';

    fs.writeFileSync(fileName, buffer);
    console.log(`✅ 文档已生成：${fileName}`);
    console.log(`📍 文件路径：${process.cwd()}\\${fileName}`);
  } catch (error) {
    console.error('❌ 生成文档失败：', error);
  }
}

generateDoc();
