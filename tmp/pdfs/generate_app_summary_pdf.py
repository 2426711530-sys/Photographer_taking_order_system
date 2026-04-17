from pathlib import Path

import fitz
from pypdf import PdfReader
from reportlab.lib import colors
from reportlab.lib.enums import TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import mm
from reportlab.pdfbase.cidfonts import UnicodeCIDFont
from reportlab.pdfbase import pdfmetrics
from reportlab.platypus import ListFlowable, ListItem, Paragraph, SimpleDocTemplate, Spacer


ROOT = Path(__file__).resolve().parents[2]
OUT_DIR = ROOT / "output" / "pdf"
TMP_DIR = ROOT / "tmp" / "pdfs"
PDF_PATH = OUT_DIR / "app_summary_cn.pdf"
PNG_PATH = TMP_DIR / "app_summary_cn_page1.png"


def build_styles():
    pdfmetrics.registerFont(UnicodeCIDFont("STSong-Light"))
    styles = getSampleStyleSheet()
    styles.add(
        ParagraphStyle(
            name="TitleCN",
            parent=styles["Title"],
            fontName="STSong-Light",
            fontSize=18,
            leading=22,
            textColor=colors.HexColor("#16324F"),
            spaceAfter=8,
            alignment=TA_LEFT,
        )
    )
    styles.add(
        ParagraphStyle(
            name="BodyCN",
            parent=styles["BodyText"],
            fontName="STSong-Light",
            fontSize=8.9,
            leading=11.2,
            textColor=colors.HexColor("#1E293B"),
            spaceAfter=2,
        )
    )
    styles.add(
        ParagraphStyle(
            name="SectionCN",
            parent=styles["Heading2"],
            fontName="STSong-Light",
            fontSize=11.2,
            leading=13.2,
            textColor=colors.HexColor("#0F4C5C"),
            spaceBefore=4,
            spaceAfter=3,
        )
    )
    styles.add(
        ParagraphStyle(
            name="NoteCN",
            parent=styles["BodyText"],
            fontName="STSong-Light",
            fontSize=8.2,
            leading=10.2,
            textColor=colors.HexColor("#475569"),
        )
    )
    return styles


def section_heading(text, styles):
    return Paragraph(f"<b>{text}</b>", styles["SectionCN"])


def bullet_list(items, styles, left_indent=10):
    return ListFlowable(
        [
            ListItem(Paragraph(item, styles["BodyCN"]), leftIndent=0)
            for item in items
        ],
        bulletType="bullet",
        start="circle",
        leftIndent=left_indent,
        bulletFontName="STSong-Light",
        bulletFontSize=8,
        bulletOffsetY=1,
        spaceBefore=1,
        spaceAfter=2,
    )


def generate_pdf():
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    TMP_DIR.mkdir(parents=True, exist_ok=True)
    styles = build_styles()

    story = []
    story.append(Paragraph("摄影师接单系统应用摘要", styles["TitleCN"]))
    story.append(
        Paragraph(
            "基于仓库证据整理；若仓库未给出明确说明，以下条目直接标注为 Not found in repo。",
            styles["NoteCN"],
        )
    )
    story.append(Spacer(1, 2 * mm))

    story.append(section_heading("它是什么", styles))
    story.append(
        Paragraph(
            "这是一个围绕摄影服务预约与履约的应用，仓库包含 Spring Boot 3 后端、Vue 3 管理端，以及 uni-app 客户端。"
            "从控制器、页面与 SQL 脚本看，它覆盖套餐管理、预约下单、订单交付、帖子社区和聊天沟通。",
            styles["BodyCN"],
        )
    )

    story.append(section_heading("它面向谁", styles))
    story.append(
        Paragraph(
            "主要用户画像是需要管理套餐、接单、拍摄交付与内容发布的摄影师；同时服务下单客户和后台运营/审核人员。",
            styles["BodyCN"],
        )
    )

    story.append(section_heading("它能做什么", styles))
    story.append(
        bullet_list(
            [
                "管理后台可处理用户、摄影师、订单、套餐、分类与内容审核。",
                "客户端支持预约下单；`BookedController` 结合 Redisson 分布式锁控制时间槽，降低超卖风险。",
                "订单流程覆盖支付、接单、开拍、交付、确认收货、取消与退款。",
                "帖子模块支持发帖、详情、发布者历史、评论与点赞，并配有内容审核能力。",
                "会话模块提供会话列表、历史消息与 WebSocket/STOMP 实时聊天。",
                "文件上传与订单交付能力已落到代码与表结构，且接入阿里云 OSS。",
                "仓库包含微信登录、用户位置保存与附近内容查询相关接口。",
            ],
            styles,
        )
    )

    story.append(section_heading("它如何工作", styles))
    story.append(
        bullet_list(
            [
                "前端层：`webFront/my-vue3-app` 是 Vue 3 + Vite 管理端；`wxFront/.../photographer_taking_order_system` 是 uni-app 客户端。",
                "接口层：Spring Boot 按 `controller/admin`、`controller/client`、`controller/ws` 暴露后台、客户端与聊天接口；JWT 拦截器负责鉴权。",
                "业务层：`service`/`service.impl` 组织预约、订单、帖子、会话、登录等逻辑；MyBatis `mapper` + XML 访问数据。",
                "数据层：`src/main/resources/sqlGen` 显示核心表包括 `orders`、`packages`、`photographer`、`posts`、`conversation`、`chat_message` 等，共 20 份 SQL 脚本。",
                "基础设施：`application-dev.yaml` 和配置类显示项目使用 MySQL、Redis/Redisson、RabbitMQ、WebSocket、阿里云 OSS、微信登录与高德定位。",
            ],
            styles,
            left_indent=9,
        )
    )

    story.append(section_heading("如何运行", styles))
    story.append(
        bullet_list(
            [
                "准备 Java 17、MySQL、Redis、RabbitMQ、Node.js；uni-app 的具体运行工具链 Not found in repo。",
                "导入 `src/main/resources/sqlGen/*.sql`，并按 `.env.example` 或 `src/main/resources/application-dev.yaml` 配置数据库、Redis、RabbitMQ、OSS、微信与 JWT。",
                "在仓库根目录执行 `./mvnw.cmd spring-boot:run` 启动后端，默认端口是 `8080`。",
                "管理端进入 `webFront/my-vue3-app` 后执行 `npm install`、`npm run dev`。",
                "客户端进入 `wxFront/photographer_taking_order_system/photographer_taking_order_system` 后可先执行 `npm install`；启动脚本 Not found in repo。",
            ],
            styles,
        )
    )

    doc = SimpleDocTemplate(
        str(PDF_PATH),
        pagesize=A4,
        leftMargin=14 * mm,
        rightMargin=14 * mm,
        topMargin=12 * mm,
        bottomMargin=12 * mm,
        title="摄影师接单系统应用摘要",
        author="OpenAI Codex",
    )
    doc.build(story)


def validate_pdf():
    reader = PdfReader(str(PDF_PATH))
    if len(reader.pages) != 1:
        raise RuntimeError(f"Expected 1 page, got {len(reader.pages)} pages")


def render_preview():
    doc = fitz.open(PDF_PATH)
    page = doc.load_page(0)
    pix = page.get_pixmap(matrix=fitz.Matrix(2, 2), alpha=False)
    pix.save(PNG_PATH)
    doc.close()


if __name__ == "__main__":
    generate_pdf()
    validate_pdf()
    render_preview()
    print(PDF_PATH)
    print(PNG_PATH)
