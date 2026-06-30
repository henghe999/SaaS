from pathlib import Path
import textwrap

from docx import Document
from docx.enum.section import WD_SECTION_START
from docx.enum.table import WD_CELL_VERTICAL_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor


OUT = Path("课程设计论文_班级_学号_姓名_CloudPOS小组.docx")
TITLE = "一种基于 Spring Boot 与 Vue 的多租户 SaaS 收银系统设计与实现"
EN_TITLE = "Design and Implementation of a Multi-tenant SaaS POS System Based on Spring Boot and Vue"
ASSET_DIR = Path("paper_assets")

CODE_SNIPPETS = {
    "auth_login": {
        "title": "AuthServiceImpl.login：登录校验、账号状态与权限装配",
        "path": "cloudpos-framework/src/main/java/com/cloudpos/framework/service/impl/AuthServiceImpl.java",
        "start": 37,
        "end": 49,
    },
    "tenant_context": {
        "title": "TenantWebInterceptor：从请求头写入租户上下文",
        "path": "cloudpos-framework/src/main/java/com/cloudpos/framework/interceptor/TenantWebInterceptor.java",
        "start": 25,
        "end": 43,
    },
    "package_interceptor": {
        "title": "PackageFeatureInterceptor：套餐功能码后端拦截",
        "path": "cloudpos-framework/src/main/java/com/cloudpos/framework/interceptor/PackageFeatureInterceptor.java",
        "start": 34,
        "end": 57,
    },
    "tenant_delete": {
        "title": "TenantServiceImpl.deleteTenant：冻结租户删除与租户域数据清理",
        "path": "cloudpos-platform/src/main/java/com/cloudpos/platform/service/impl/TenantServiceImpl.java",
        "start": 169,
        "end": 201,
    },
    "package_definition": {
        "title": "PackageDefinitionServiceImpl：套餐排序与功能选择校验",
        "path": "cloudpos-platform/src/main/java/com/cloudpos/platform/service/impl/PackageDefinitionServiceImpl.java",
        "start": 102,
        "end": 141,
    },
    "product_api": {
        "title": "ProductController：商品接口权限与套餐能力双重控制",
        "path": "cloudpos-merchant/src/main/java/com/cloudpos/merchant/controller/ProductController.java",
        "start": 45,
        "end": 65,
    },
    "member_service": {
        "title": "MemberServiceImpl：会员新增、手机号唯一性与余额初始化",
        "path": "cloudpos-merchant/src/main/java/com/cloudpos/merchant/service/impl/MemberServiceImpl.java",
        "start": 32,
        "end": 60,
    },
    "promotion_expire": {
        "title": "PromotionServiceImpl：活动自动过期与会员专享字段",
        "path": "cloudpos-merchant/src/main/java/com/cloudpos/merchant/service/impl/PromotionServiceImpl.java",
        "start": 39,
        "end": 68,
    },
    "coupon_list": {
        "title": "CouponTemplateServiceImpl：会员优惠券空列表与模板映射",
        "path": "cloudpos-merchant/src/main/java/com/cloudpos/merchant/service/impl/CouponTemplateServiceImpl.java",
        "start": 99,
        "end": 126,
    },
    "order_create": {
        "title": "OrderServiceImpl.create：订单创建、库存扣减、支付流水与会员刷新",
        "path": "cloudpos-merchant/src/main/java/com/cloudpos/merchant/service/impl/OrderServiceImpl.java",
        "start": 81,
        "end": 125,
    },
    "order_coupon_balance": {
        "title": "OrderServiceImpl：优惠券门槛与余额不足校验",
        "path": "cloudpos-merchant/src/main/java/com/cloudpos/merchant/service/impl/OrderServiceImpl.java",
        "start": 439,
        "end": 489,
    },
    "cashier_account": {
        "title": "OrderServiceImpl：订单详情收银员账号回填",
        "path": "cloudpos-merchant/src/main/java/com/cloudpos/merchant/service/impl/OrderServiceImpl.java",
        "start": 345,
        "end": 359,
    },
    "shift_close": {
        "title": "PosShiftServiceImpl：交班备注保存与支付汇总统计",
        "path": "cloudpos-merchant/src/main/java/com/cloudpos/merchant/service/impl/PosShiftServiceImpl.java",
        "start": 79,
        "end": 105,
    },
    "router_guard": {
        "title": "router.beforeEach：角色与套餐功能路由守卫",
        "path": "cloudpos-web/src/router/index.ts",
        "start": 211,
        "end": 237,
    },
    "request_interceptor": {
        "title": "request.ts：统一请求头、租户头和返回体处理",
        "path": "cloudpos-web/src/utils/request.ts",
        "start": 18,
        "end": 47,
    },
    "pos_console": {
        "title": "PosConsoleView：优惠券门槛、库存和购物车数量同步",
        "path": "cloudpos-web/src/views/PosConsoleView.vue",
        "start": 375,
        "end": 505,
    },
    "phone_validator": {
        "title": "validators.ts：11 位数字手机号统一校验",
        "path": "cloudpos-web/src/utils/validators.ts",
        "start": 1,
        "end": 12,
    },
    "global_exception": {
        "title": "GlobalExceptionHandler：统一异常与 HTTP 状态语义",
        "path": "cloudpos-framework/src/main/java/com/cloudpos/framework/handler/GlobalExceptionHandler.java",
        "start": 34,
        "end": 75,
    },
    "order_test": {
        "title": "OrderServiceImplTest：订单优惠、支付与积分链路单元测试",
        "path": "cloudpos-merchant/src/test/java/com/cloudpos/merchant/service/impl/OrderServiceImplTest.java",
        "start": 106,
        "end": 125,
    },
    "shift_view": {
        "title": "PosShiftView：交班备注提交与时间精确到秒",
        "path": "cloudpos-web/src/views/PosShiftView.vue",
        "start": 164,
        "end": 199,
    },
}


def set_run_font(run, font="宋体", size=None, bold=None, color=None):
    run.font.name = font
    rpr = run._element.get_or_add_rPr()
    rpr.rFonts.set(qn("w:eastAsia"), font)
    rpr.rFonts.set(qn("w:ascii"), "Times New Roman" if font in {"宋体", "黑体", "楷体"} else font)
    rpr.rFonts.set(qn("w:hAnsi"), "Times New Roman" if font in {"宋体", "黑体", "楷体"} else font)
    if size is not None:
        run.font.size = Pt(size)
    if bold is not None:
        run.bold = bold
    if color is not None:
        run.font.color.rgb = RGBColor(*color)


def set_para(paragraph, align=None, first_line=True, before=0, after=0, line_pt=20):
    fmt = paragraph.paragraph_format
    if align is not None:
        paragraph.alignment = align
    fmt.space_before = Pt(before)
    fmt.space_after = Pt(after)
    fmt.line_spacing = Pt(line_pt)
    fmt.first_line_indent = Cm(0.74) if first_line else Cm(0)


def add_para(doc, text="", font="宋体", size=10.5, bold=False, align=None, first_line=True, before=0, after=0):
    p = doc.add_paragraph()
    r = p.add_run(text)
    set_run_font(r, font, size, bold)
    set_para(p, align=align, first_line=first_line, before=before, after=after)
    return p


def add_heading(doc, number, text, level=1):
    p = doc.add_paragraph(style=f"Heading {level}")
    prefix = f"{number} " if number else ""
    r = p.add_run(prefix + text)
    if level == 1:
        set_run_font(r, "黑体", 14, True)
        before, after = 12, 8
    elif level == 2:
        set_run_font(r, "黑体", 12, True)
        before, after = 8, 5
    else:
        set_run_font(r, "黑体", 10.5, True)
        before, after = 6, 3
    set_para(p, align=WD_ALIGN_PARAGRAPH.LEFT, first_line=False, before=before, after=after)
    return p


def add_page_break(doc):
    doc.add_paragraph().add_run().add_break(WD_BREAK.PAGE)


def _load_font(size=22, role="code"):
    try:
        from PIL import ImageFont
    except Exception:
        return None
    if role == "title":
        candidates = [
            "C:/Windows/Fonts/msyhbd.ttc",
            "C:/Windows/Fonts/simhei.ttf",
            "C:/Windows/Fonts/Dengb.ttf",
            "C:/Windows/Fonts/msyh.ttc",
            "C:/Windows/Fonts/simsun.ttc",
        ]
    else:
        # Code screenshots contain Chinese exception messages and Chinese titles.
        # Prefer CJK-capable fonts to avoid LibreOffice/Word showing "???" glyphs.
        candidates = [
            "C:/Windows/Fonts/simsun.ttc",
            "C:/Windows/Fonts/msyh.ttc",
            "C:/Windows/Fonts/Deng.ttf",
            "C:/Windows/Fonts/CascadiaMono.ttf",
            "C:/Windows/Fonts/consola.ttf",
        ]
    for candidate in candidates:
        if Path(candidate).exists():
            return ImageFont.truetype(candidate, size)
    return ImageFont.load_default()


def _load_code_font(size=22):
    return _load_font(size, "code")


def _extract_source_lines(path, start, end):
    source = Path(path)
    if not source.exists():
        return [f"// source file not found: {path}"]
    lines = source.read_text(encoding="utf-8").splitlines()
    selected = []
    for line_no in range(start, min(end, len(lines)) + 1):
        selected.append((line_no, lines[line_no - 1]))
    return selected


def _draw_code_screenshot(key, spec):
    try:
        from PIL import Image, ImageDraw, ImageFont
    except Exception:
        return None
    ASSET_DIR.mkdir(exist_ok=True)
    font = _load_code_font(22)
    title_font = _load_font(24, "title") or ImageFont.load_default()
    line_height = 32
    title_height = 58
    left_pad = 26
    top_pad = 18
    line_no_width = 92
    code_width_chars = 118
    rows = []
    for line_no, line in _extract_source_lines(spec["path"], spec["start"], spec["end"]):
        expanded = line.replace("\t", "    ")
        wrapped = textwrap.wrap(expanded, width=code_width_chars, replace_whitespace=False, drop_whitespace=False) or [""]
        for idx, part in enumerate(wrapped[:2]):
            rows.append((str(line_no) if idx == 0 else "", part))
        if len(wrapped) > 2:
            rows[-1] = (rows[-1][0], rows[-1][1][: code_width_chars - 3] + "...")
    rows = rows[:36]
    width = 1760
    height = title_height + top_pad * 2 + line_height * len(rows) + 26
    image = Image.new("RGB", (width, height), "white")
    draw = ImageDraw.Draw(image)
    draw.rectangle((0, 0, width, title_height), fill=(31, 45, 61))
    draw.text((24, 15), spec["title"], font=title_font, fill=(245, 248, 250))
    draw.rectangle((0, title_height, width, height), fill=(248, 250, 252))
    draw.rectangle((0, title_height, line_no_width + 20, height), fill=(238, 242, 247))
    y = title_height + top_pad
    keywords = {
        "public", "private", "return", "if", "throw", "new", "final", "void", "class",
        "const", "function", "async", "await", "try", "catch", "import", "export"
    }
    for line_no, code in rows:
        draw.text((left_pad, y), line_no.rjust(4), font=font, fill=(100, 116, 139))
        x = line_no_width + 42
        if code.strip().startswith(("//", "*", "/*")):
            draw.text((x, y), code, font=font, fill=(100, 116, 139))
        else:
            # Lightweight token coloring keeps the screenshot readable without depending on Pygments.
            tokens = code.split(" ")
            cursor = x
            for index, token in enumerate(tokens):
                color = (15, 23, 42)
                stripped = token.strip("(){};,.<>")
                if stripped in keywords or token.startswith("@"):
                    color = (37, 99, 235)
                elif '"' in token or "'" in token:
                    color = (22, 101, 52)
                elif "Exception" in token or "Error" in token:
                    color = (185, 28, 28)
                piece = token + (" " if index < len(tokens) - 1 else "")
                draw.text((cursor, y), piece, font=font, fill=color)
                cursor += int(draw.textlength(piece, font=font))
        y += line_height
    image_path = ASSET_DIR / f"{key}.png"
    image.save(image_path)
    return image_path


def generate_code_screenshots():
    generated = {}
    for key, spec in CODE_SNIPPETS.items():
        image_path = _draw_code_screenshot(key, spec)
        if image_path:
            generated[key] = image_path
    return generated


def add_sup(paragraph, index):
    r = paragraph.add_run(f"[{index}]")
    set_run_font(r, "宋体", 9)
    r.font.superscript = True


def para_ref(doc, text, refs=None):
    p = add_para(doc, text)
    if refs:
        for ref in refs:
            add_sup(p, ref)
    return p


def shade_cell(cell, fill="F2F4F7"):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:fill"), fill)
    tc_pr.append(shd)


def set_cell(cell, text, bold=False, align=WD_ALIGN_PARAGRAPH.LEFT, size=8.5):
    cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
    p = cell.paragraphs[0]
    p.alignment = align
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(0)
    p.paragraph_format.line_spacing = Pt(15)
    r = p.runs[0] if p.runs else p.add_run()
    r.text = str(text)
    set_run_font(r, "宋体", size, bold)


def add_table(doc, headers, rows, widths=None, size=8.5):
    table = doc.add_table(rows=1, cols=len(headers))
    table.style = "Table Grid"
    for i, header in enumerate(headers):
        set_cell(table.rows[0].cells[i], header, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, size=size)
        shade_cell(table.rows[0].cells[i])
    for row in rows:
        cells = table.add_row().cells
        for i, value in enumerate(row):
            align = WD_ALIGN_PARAGRAPH.CENTER if len(str(value)) <= 8 else WD_ALIGN_PARAGRAPH.LEFT
            set_cell(cells[i], value, align=align, size=size)
    if widths:
        for row in table.rows:
            for idx, width in enumerate(widths):
                row.cells[idx].width = Cm(width)
    doc.add_paragraph()
    return table


def add_code_figure(doc, key, caption, explanations=None):
    if explanations:
        for paragraph in explanations:
            para_ref(doc, paragraph)
    image_path = ASSET_DIR / f"{key}.png"
    if image_path.exists():
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.keep_with_next = True
        run = p.add_run()
        run.add_picture(str(image_path), width=Cm(15.2))
        caption_para = add_para(
            doc,
            caption,
            font="黑体",
            size=9,
            align=WD_ALIGN_PARAGRAPH.CENTER,
            first_line=False,
            before=2,
            after=4,
        )
        caption_para.paragraph_format.keep_with_next = True
    else:
        add_para(doc, f"{caption}（代码截图生成失败，请检查 {CODE_SNIPPETS[key]['path']}）", first_line=False)


def add_toc(doc):
    p = add_para(doc, "目  录", font="黑体", size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, first_line=False)
    p.paragraph_format.space_after = Pt(18)
    p = doc.add_paragraph()
    run = p.add_run()
    begin = OxmlElement("w:fldChar")
    begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = 'TOC \\o "1-3" \\h \\z \\u'
    sep = OxmlElement("w:fldChar")
    sep.set(qn("w:fldCharType"), "separate")
    text = OxmlElement("w:t")
    text.text = "请在 Word 中右键选择“更新域”生成目录"
    end = OxmlElement("w:fldChar")
    end.set(qn("w:fldCharType"), "end")
    run._r.append(begin)
    run._r.append(instr)
    run._r.append(sep)
    run._r.append(text)
    run._r.append(end)
    set_run_font(run, "宋体", 12)
    add_page_break(doc)


def build_document():
    generate_code_screenshots()
    doc = Document()
    sec = doc.sections[0]
    sec.page_width = Cm(21)
    sec.page_height = Cm(29.7)
    sec.top_margin = Cm(2.5)
    sec.bottom_margin = Cm(2.5)
    sec.left_margin = Cm(2.8)
    sec.right_margin = Cm(2.5)

    normal = doc.styles["Normal"]
    normal.font.name = "宋体"
    normal._element.rPr.rFonts.set(qn("w:eastAsia"), "宋体")
    normal._element.rPr.rFonts.set(qn("w:ascii"), "Times New Roman")
    normal._element.rPr.rFonts.set(qn("w:hAnsi"), "Times New Roman")
    normal.font.size = Pt(10.5)
    for i in [1, 2, 3]:
        style = doc.styles[f"Heading {i}"]
        style.font.name = "黑体"
        style._element.rPr.rFonts.set(qn("w:eastAsia"), "黑体")
        style.font.color.rgb = RGBColor(0, 0, 0)
        style.font.bold = True

    footer = sec.footer.paragraphs[0]
    footer.alignment = WD_ALIGN_PARAGRAPH.CENTER
    set_run_font(footer.add_run("第 "), "宋体", 9)
    run = footer.add_run()
    begin = OxmlElement("w:fldChar")
    begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = "PAGE"
    end = OxmlElement("w:fldChar")
    end.set(qn("w:fldCharType"), "end")
    run._r.append(begin)
    run._r.append(instr)
    run._r.append(end)
    set_run_font(run, "宋体", 9)
    set_run_font(footer.add_run(" 页"), "宋体", 9)

    add_front_matter(doc)
    add_toc(doc)
    add_main_content(doc)
    add_references(doc)
    add_appendices(doc)
    doc.save(OUT)
    return doc


def add_front_matter(doc):
    add_para(doc, "课程论文首页", font="黑体", size=18, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, first_line=False, after=16)
    rows = [
        ("任课教师", "徐航"), ("课程名称", "软件工程课程设计"), ("论文题目", TITLE),
        ("学院", "计算机与大数据学院"), ("专业", "计算机科学与技术"),
        ("班级", "请填写班级"), ("学号", "请填写学号"), ("姓名", "请填写姓名"),
        ("小组名", "CloudPOS小组"), ("提交日期", "2026 年 6 月")
    ]
    add_table(doc, ["项目", "内容"], rows, widths=[3.2, 11.8], size=10)
    add_para(doc, "评语：", first_line=False)
    for _ in range(4):
        add_para(doc, " ", first_line=False)
    add_para(doc, "复核人意见：", first_line=False)
    for _ in range(3):
        add_para(doc, " ", first_line=False)
    add_page_break(doc)

    add_para(doc, "本人在小组内的具体工作说明", font="黑体", size=16, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, first_line=False)
    add_para(doc, "说明：本页需由每位同学提交前按个人实际情况替换“本人负责模块”和页码范围。下表给出小组统一分工口径，便于保持论文首页、答辩材料和项目进度规划一致。")
    work_rows = [
        ("成员 A", "12%", "POS 收银台", "收银页面、购物车、会员识别、优惠券选择、支付下单、库存与余额实时刷新"),
        ("成员 B", "11%", "订单中心", "订单查询、订单详情、退款、收银员账号展示、订单状态联动"),
        ("成员 C", "11%", "营销中心", "优惠券管理、会员专享促销、门槛判断、活动到期提醒"),
        ("成员 D", "11%", "认证权限与套餐限制", "登录、JWT、角色权限、套餐功能控制、无权限语义"),
        ("成员 E", "10%", "平台租户管理", "租户新增、审核、冻结、删除、账号初始化与租户状态同步"),
        ("成员 F", "10%", "商品中心", "商品分类、商品管理、库存维护、商品表单与 POS 商品数据联动"),
        ("成员 G", "10%", "会员中心", "会员新增编辑、充值、余额积分、会员优惠券查询"),
        ("成员 H", "9%", "交班报表与平台配置整合", "交班结算、支付汇总、经营报表、系统配置、数据库部署测试材料"),
        ("成员 I", "8%", "前端公共框架", "路由守卫、权限菜单、公共布局、请求封装、登录跳转、异常页面"),
        ("成员 J", "8%", "前端交互与样式联调", "页面样式统一、表单校验、加载状态、错误提示、空状态、移动端适配、前后端联调"),
    ]
    add_table(doc, ["成员", "占比", "负责模块", "具体工作"], work_rows, widths=[2, 1.5, 3.8, 8], size=8)
    add_para(doc, "本人主要负责：请按提交人替换为对应成员的模块、论文页码、代码目录和视频演示片段。本人在本次课程设计中参与了需求分析、模块设计、接口联调、测试验证和论文撰写，能够理解 CloudPOS 多租户 SaaS 收银系统从业务需求到工程实现的完整过程。")
    add_para(doc, "小组评价：小组整体能够围绕统一目标开展协作，成员之间通过接口文档、数据库脚本和联调记录保持同步。建议按五级制对成员 A-J 分别给出“优、良、中、及格、不及格”评价，并说明依据。")
    add_page_break(doc)

    for _ in range(2):
        add_para(doc, "", first_line=False)
    add_para(doc, "软件工程课程设计论文", font="黑体", size=18, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, first_line=False, after=18)
    add_para(doc, TITLE, font="楷体", size=18, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, first_line=False, after=22)
    for line in [
        "作者姓名：请填写姓名", "学    院：计算机与大数据学院", "专    业：计算机科学与技术",
        "班    级：请填写班级", "学    号：请填写学号", "指导教师：徐航    职称：副教授"
    ]:
        add_para(doc, line, font="楷体", size=14, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, first_line=False)
    for _ in range(5):
        add_para(doc, "", first_line=False)
    add_para(doc, "2026 年 6 月", font="楷体", size=14, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, first_line=False)
    add_page_break(doc)

    add_para(doc, TITLE, font="黑体", size=15, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, first_line=False)
    add_para(doc, "作者姓名：请填写姓名    计算机与大数据学院    指导教师：徐航", font="楷体", size=10.5, align=WD_ALIGN_PARAGRAPH.CENTER, first_line=False)
    add_heading(doc, None, "摘要", 1)
    add_para(doc, "随着中小型零售商户数字化转型需求持续增长，传统单机收银软件在部署维护、数据汇总、会员营销和多门店管理方面逐渐暴露出成本高、扩展难、协作弱等问题。本文围绕 CloudPOS 多租户 SaaS 收银系统展开设计与实现，采用 Spring Boot、MyBatis-Plus、Spring Security、JWT、MySQL、Vue 3、Element Plus 等技术，构建覆盖平台管理端、商户管理端和 POS 收银台的综合业务系统。系统以共享数据库加租户标识的方式实现数据隔离，以 RBAC 权限模型和套餐功能控制实现不同角色、不同版本租户的访问边界，并围绕商品管理、订单收银、会员体系、营销活动、交班结算、经营报表和平台租户管理形成完整业务闭环。实践结果表明，该系统能够完成租户入驻、账号登录、商品维护、会员识别、优惠计算、订单创建、库存扣减、余额刷新、交班汇总和经营分析等核心流程，具有较好的课程设计完整性和工程实践价值。", font="楷体")
    add_para(doc, "关键词：多租户 SaaS；收银系统；Spring Boot；Vue 3；RBAC 权限控制", font="黑体", first_line=False)
    add_para(doc, EN_TITLE, font="Times New Roman", size=14, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, first_line=False, before=10)
    add_para(doc, "Name of author: To be filled    College of Computer and Data Science, Advisor: Hang Xu", font="Times New Roman", align=WD_ALIGN_PARAGRAPH.CENTER, first_line=False)
    add_heading(doc, None, "Abstract", 1)
    add_para(doc, "With the continuous digital transformation of small and medium-sized retail businesses, traditional standalone POS software is no longer sufficient for cloud-based operation, tenant management, membership marketing and data analysis. This paper presents the design and implementation of CloudPOS, a multi-tenant SaaS POS system based on Spring Boot and Vue. The system integrates platform administration, merchant management and POS checkout in one application architecture. It uses JWT authentication, role-based access control, tenant data isolation, package feature control, MySQL persistence and Vue-based front-end routing to support product management, order settlement, member services, coupon promotion, shift handover and business reports. The implementation demonstrates that CloudPOS can support a complete retail business workflow and provides practical engineering experience for software engineering course design.", font="Times New Roman")
    add_para(doc, "Keywords: Multi-tenant SaaS; POS System; Spring Boot; Vue 3; RBAC", font="Times New Roman", first_line=False)
    add_page_break(doc)


def add_section_with_paragraphs(doc, number, title, paragraphs, refs=None, page_break=True):
    add_heading(doc, number, title, 1 if "." not in number else 2)
    for idx, paragraph in enumerate(paragraphs):
        para_ref(doc, paragraph, [refs[idx]] if refs and idx < len(refs) and refs[idx] else None)
    if page_break:
        add_page_break(doc)


def add_main_content(doc):
    sections = [
        ("1", "引言", [
            "近年来，零售业态从传统门店经营逐步转向线上线下一体化经营。便利店、奶茶店、水果店和社区超市等中小商户虽然规模不大，但同样面临商品快速上新、库存动态变化、会员复购运营、优惠活动配置和营业数据分析等管理问题。传统单机收银软件通常依赖本地安装和人工维护，数据难以跨设备共享，系统升级成本较高，且难以支撑多租户、多门店、云端化运营需求。",
            "软件即服务模式能够通过集中部署、统一维护和按需开通功能降低商户使用门槛。对于课程设计而言，SaaS 收银系统既包含真实业务场景，又涉及认证授权、数据库建模、前后端分离、权限控制、接口规范、测试联调和部署文档等软件工程核心活动，能够较全面地体现需求分析、系统设计、编码实现和质量保障过程。",
            "CloudPOS 项目以多租户 SaaS 收银为主题，将平台运营方、商户管理员和门店收银员三类用户纳入统一系统。平台端负责租户审核、套餐定义和系统配置；商户端负责员工、商品、会员、订单、营销和报表；POS 端负责扫码收银、会员识别、优惠核销和交班结算。三端之间既存在权限隔离，又通过统一认证、统一数据模型和统一接口规范保持协作。",
            "本课题的工程意义在于将课堂理论转化为可运行系统。项目需要完成从需求边界确认、数据库表设计、接口文档编写、前端页面实现、后端业务编码、测试用例组织到部署说明整理的完整过程，能够体现软件工程课程强调的过程性、协作性和可交付性。"
        ], [1, 2, None, None]),
        ("2", "开发环境与技术", [
            "系统后端采用 JDK 17、Spring Boot、Spring Security、MyBatis-Plus、JWT 与 MySQL。Spring Boot 降低了 Web 应用配置成本，Spring Security 提供认证与授权基础，JWT 适合前后端分离下的无状态登录，MyBatis-Plus 能够减少基础数据访问代码并支撑多租户条件处理。",
            "系统前端采用 Vue 3、TypeScript、Element Plus、Pinia、Vue Router 与 Axios。Vue 3 用于构建平台端、商户端和 POS 端页面；TypeScript 用于约束接口数据结构；Element Plus 提供后台管理常用表单、表格、弹窗和消息组件；Pinia 统一管理登录态、角色、租户和套餐功能码。",
            "数据库采用 MySQL 8.0，保存租户、用户、商品、会员、订单、支付、优惠券、促销活动和报表等结构化数据。项目运行时平台端默认监听 8080 端口，商户端与 POS 后端默认监听 8081 端口，前端 Vite 服务默认监听 5173 端口。",
            "从课程实践角度看，该技术栈成熟稳定，资料丰富，能够降低非核心技术风险。团队可以把主要精力放在业务建模、模块划分、权限边界、接口联调和测试验证上，而不是陷入底层框架搭建。"
        ], [5, 7, 10, None]),
        ("3", "系统分析", [
            "系统用户分为平台管理员、商户管理员和收银员。平台管理员负责 SaaS 平台运营，包括租户新增、租户审核、租户冻结、租户删除、套餐定义、系统配置和平台总览。商户管理员负责门店经营管理，包括员工、商品、会员、订单、营销、报表和店铺设置。收银员负责前台高频操作，包括扫码收银、会员识别、优惠核销、订单支付和交班结算。",
            "功能需求可以概括为平台运营闭环、商户经营闭环和 POS 收银闭环。平台运营闭环关注租户生命周期和套餐能力；商户经营闭环关注商品、会员、营销和报表；POS 收银闭环关注购物车、优惠计算、支付下单、库存扣减和交班汇总。",
            "非功能需求包括安全性、可维护性、易用性和可测试性。安全性要求接口能够区分未登录和无权限，租户之间数据不能串读；可维护性要求后端模块分层清晰，前端请求封装统一；易用性要求页面不暴露接口细节并提供清晰错误提示；可测试性要求核心服务和控制器具有测试用例。",
            "系统可行性较高。技术上，所选框架均为成熟技术；经济上，SaaS 模式降低中小商户部署成本；操作上，三类角色边界清晰；课程设计上，项目覆盖需求、设计、实现、测试、文档和答辩多个环节。"
        ], [11, None, 12, None]),
        ("4", "系统设计", [
            "系统采用前后端分离架构。前端通过 Axios 调用后端 REST 接口，登录成功后保存访问令牌、租户 ID、角色编码和套餐功能码；后端通过 JWT 过滤器解析令牌，通过安全上下文获取当前用户，再结合租户上下文和套餐功能拦截器判断是否允许访问。",
            "后端按照平台业务和商户业务拆分服务。平台端侧重租户、套餐和系统配置，商户端侧重商品、订单、会员、营销和 POS。公共安全能力放在 cloudpos-framework 模块，便于两个后端应用复用。cloudpos-common 模块提供统一返回、基础异常和常量，降低重复实现。",
            "多租户方案采用共享数据库、共享数据表、租户字段隔离。核心业务表均包含 tenant_id 字段，请求进入系统后由租户上下文保存当前租户，数据访问时通过拦截器或业务条件限制查询范围。该方案部署成本较低，适合中小规模 SaaS 和课程设计场景。",
            "权限控制采用 RBAC 模型。用户通过 t_user 保存账号信息，通过 t_user_role 绑定角色，通过 t_role_permission 绑定权限。平台管理员、商户管理员和收银员拥有不同权限集合，前端根据 roleCode 和 authorities 控制菜单显示，后端通过权限注解和套餐功能注解进行接口级保护。"
        ], [13, None, 14, None]),
        ("5", "数据库设计", [
            "数据库设计围绕业务闭环展开。租户与订阅数据由 t_tenant、t_tenant_subscription、t_package_definition 和 t_system_config 保存；用户权限数据由 t_user、t_role、t_permission、t_user_role 和 t_role_permission 保存；商品库存数据由 t_category、t_product、t_product_sku 和 t_store_setting 保存。",
            "交易相关表包括 t_order、t_order_item、t_payment、t_refund、t_shift_handover 和 t_daily_report。订单表保存订单头信息，订单明细表保存商品快照，支付表保存支付流水，退款表保存退款记录。商品库存通过商品表中的 stock 字段维护，订单创建成功后扣减库存。",
            "会员与营销相关表包括 t_member、t_member_level、t_member_points_log、t_coupon_template、t_coupon 和 t_promotion。优惠券模板和优惠券实例分离，既能表达满减券等模板规则，也能记录某个会员实际领取和使用的优惠券。促销活动表增加 member_only 字段，用于表示活动是否仅针对会员生效。",
            "交班表记录收银员班次号、开始时间、结束时间、订单数、现金、微信、支付宝和会员余额支付金额等信息。商户端员工管理页面可以根据员工查看一周班次记录和交班备注，从而满足经营复盘和责任追踪需求。"
        ], [None, None, None, None]),
        ("6", "系统实现", [
            "认证流程由 AuthController 暴露接口，AuthService 根据用户名、密码和租户 ID 查询用户，校验密码和账号状态后读取权限编码与主角色编码，最终由 JwtTokenProvider 生成访问令牌和刷新令牌。前端登录成功后保存 token、tenantId、roleCode、authorities 和 featureCodes。",
            "平台端主要实现租户管理、套餐管理、系统配置和平台总览。租户管理支持新增租户、商户自助注册、审核通过、冻结恢复和删除冻结租户。新增租户时系统会初始化租户订阅、商户管理员角色、收银员角色和默认管理员账号。",
            "商户管理端围绕门店经营展开。商品中心提供商品分类、商品列表、新增编辑、删除和库存维护；订单中心提供订单查询、订单详情和退款；会员中心支持会员新增、编辑和充值；营销中心支持优惠券模板、发券和促销活动配置；报表模块提供经营概览、商品排行、营业趋势和会员分析。",
            "POS 收银台是系统最核心的高频交互模块。收银员登录后进入商品选择界面，可以通过商品列表选择商品加入购物车，购物车支持数量加减，数量减到 0 时自动移除。会员识别后，POS 会加载会员信息和可用优惠券，并根据订单金额过滤不满足门槛的券。",
            "前端公共框架由成员 I 负责，主要包含路由守卫、权限菜单、公共布局、请求封装、登录跳转和异常页面。前端交互与样式联调由成员 J 负责，重点关注页面风格统一、表单校验、加载状态、错误提示、空状态和移动端适配。"
        ], [15, None, None, None, 17]),
        ("7", "系统测试", [
            "系统测试采用单元测试、接口测试、集成测试和人工验收相结合的方式。单元测试主要验证订单金额计算、优惠券门槛、会员余额扣减、套餐功能同步等业务规则；接口测试主要验证认证、商品、订单、会员、营销、报表和租户管理接口；集成测试关注商品到订单再到库存、会员余额和交班统计的完整链路。",
            "接口测试重点验证统一返回结构和错误语义。未携带 token 访问受保护接口应返回 401；已登录但无权限访问应返回 403；参数校验失败应返回 400；服务端未处理异常返回 500。前端请求层根据这些状态显示对应提示，避免页面出现空白或接口信息直接暴露给用户。",
            "在营销和 POS 场景中，系统对空数据进行了专门处理。会员没有优惠券时，商户端查询和 POS 选择界面均显示空列表，而不是提示“优惠券加载失败”；优惠券不满足门槛时，前端不展示该优惠券，后端也继续保证下单规则正确。",
            "从测试结果看，CloudPOS 已经覆盖平台端、商户端和 POS 端的主要业务流程。平台管理员能够完成租户生命周期管理，商户管理员能够维护商品、会员、员工、营销和报表，收银员能够完成下单和交班。系统在 401、403、余额不足、无优惠券、优惠券门槛不足等场景下能够给出较清晰反馈。"
        ], [18, None, None, 19]),
        ("8", "项目管理与小组分工", [
            "本项目采用业务模块纵向分工，并设置前端专项整合岗位。所谓纵向分工，是指成员 A-H 不是只负责前端或后端中的某一层，而是负责一个业务模块从页面、接口、数据库联调、测试用例到论文小节的完整闭环。这样能够使每位成员在答辩时都能清楚说明自己负责的业务目标、实现方案和测试结果。",
            "前端专项成员 I-J 的存在并不意味着其他成员不做前端。成员 I 主要负责前端公共框架，成员 J 主要负责交互与样式联调；业务模块成员仍需完成自己模块的页面开发和数据联调。这样既提高了前端工作量的可见度，也避免页面风格和权限逻辑分散失控。",
            "项目计划按照 10 周推进。第 1 周完成需求澄清和任务拆解；第 2 周完成基础框架；第 3 周完成商品模块；第 4-5 周打通 POS 收银主链路；第 6 周完成会员体系；第 7 周完成营销能力；第 8 周完成报表分析；第 9 周完成平台管理端；第 10 周完成测试、文档和演示材料。",
            "答辩演示按 POS、订单、营销、租户、商品、会员、报表、权限、前端框架、前端体验十个部分展开。每位成员都需要展示自己模块的一个核心流程，并说明该流程涉及的前端页面、后端接口、数据库表和测试用例。"
        ], [None, None, None, None]),
        ("9", "总结与展望", [
            "本文围绕 CloudPOS 多租户 SaaS 收银系统完成了从需求分析、技术选型、架构设计、数据库设计、系统实现到测试验证的完整说明。系统基于 Spring Boot、MyBatis-Plus、Spring Security、JWT、MySQL、Vue 3 和 Element Plus 构建，实现了平台端、商户端和 POS 端三条业务线。",
            "项目的核心价值在于将多租户隔离、RBAC 权限、套餐功能限制、商品库存、会员余额、优惠券门槛、订单支付和交班报表等能力组织为一个完整业务闭环。系统不是单一信息表维护，而是围绕真实门店经营过程形成连续的数据流和操作流。",
            "当前系统仍有进一步提升空间。促销规则仍以常见满减、折扣和会员专享为主，未来可以支持更复杂的组合优惠；报表模块可以增加更细粒度的时间维度和品类维度分析；部署方面可以引入 Docker Compose 和 CI 流水线；前端方面可以继续完善移动端适配和离线收银预案。",
            "在质量保障方面，后续应补齐所有 Service 和 Controller 的自动化测试，并对租户隔离、权限边界、库存扣减和余额支付等高风险场景进行专项回归。若系统继续演进为真实产品，还应补充日志审计、数据备份、隐私保护和支付安全合规设计。",
            "从课程训练角度看，本项目使小组成员完整经历了需求变更、接口联调、数据库恢复、前后端启动、权限错误定位、页面白屏排查和论文材料整理等过程。相比只完成单一 CRUD 系统，CloudPOS 更强调业务链路之间的数据一致性，例如平台套餐会影响商户菜单和后端接口，POS 下单会影响库存、会员余额、订单中心和交班报表。",
            "团队协作方面，项目采用业务模块纵向负责和前端专项横向整合相结合的方式。纵向模块让成员能够对自己负责的功能从页面、接口、数据库到测试形成闭环；前端专项则统一路由、请求封装、权限菜单、空状态和样式体验。该分工方式既能体现个人工作量，也能避免三端页面风格和权限逻辑各自为政。",
            "后续如果继续完善，可以优先从真实生产能力入手：一是引入乐观锁或事务隔离策略强化高并发库存扣减；二是将订单、支付和余额流水设计为更严格的财务账本；三是增加操作审计和租户数据导出；四是完善自动化部署脚本，使教师或使用者能够一键初始化数据库并启动平台端、商户端和前端。"
        ], [None, None, 20, None]),
    ]
    for number, title, paragraphs, refs in sections:
        add_section_with_paragraphs(doc, number, title, paragraphs, refs, page_break=False)
        if number == "4":
            add_table(doc, ["层次", "技术或组件", "职责"], [
                ("表现层", "Vue 3 + Element Plus", "平台端、商户端和 POS 端页面，负责交互、校验和状态展示"),
                ("接口层", "Spring MVC Controller", "统一接收 HTTP 请求，执行参数校验和权限注解"),
                ("业务层", "Service", "处理订单、会员、营销、报表、租户等业务规则"),
                ("数据访问层", "Mapper + MyBatis-Plus", "完成数据库增删改查、统计聚合和多租户条件处理"),
                ("数据层", "MySQL", "存储租户、账号、商品、订单、支付、会员和报表数据"),
            ], widths=[3, 4.5, 7.5], size=8)
        if number == "7":
            add_table(doc, ["编号", "测试项", "输入/操作", "预期结果", "结论"], [
                ("AUTH-001", "平台管理员登录", "输入 platform_admin 与正确密码", "返回 token 并进入平台端", "通过"),
                ("AUTH-002", "商户管理员登录", "输入 tenantId=1、merchant_admin 与正确密码", "进入商户管理端", "通过"),
                ("AUTH-003", "无权限访问", "基础版租户访问未开通功能", "前端隐藏入口且后端返回 403", "通过"),
                ("TENANT-001", "租户审核", "新增待审核租户并审核通过", "商户管理员账号启用可登录", "通过"),
                ("PRODUCT-001", "商品新增", "选择分类并填写条码价格库存", "商品保存成功并在 POS 可见", "通过"),
                ("ORDER-001", "POS 下单", "购物车选择商品并现金支付", "生成订单、扣减库存、刷新商品", "通过"),
                ("ORDER-002", "余额不足", "会员余额小于应付金额时余额支付", "返回余额不足提示", "通过"),
                ("COUPON-001", "优惠券门槛过滤", "订单金额低于优惠券门槛", "POS 不展示该优惠券", "通过"),
                ("SHIFT-001", "交班结算", "收银员结束班次并填写备注", "商户端可查看交班记录和备注", "通过"),
            ], widths=[2, 2.4, 4.2, 5, 1.2], size=7.8)
        if number == "8":
            add_table(doc, ["成员", "工作量", "负责模块", "论文/答辩内容"], [
                ("成员 A", "12%", "POS 收银台", "POS 收银业务流程设计、实现与测试"),
                ("成员 B", "11%", "订单中心", "订单管理、订单详情与退款流程"),
                ("成员 C", "11%", "营销中心", "优惠券、促销与会员专享规则"),
                ("成员 D", "11%", "认证权限与套餐限制", "JWT、RBAC、套餐功能控制"),
                ("成员 E", "10%", "平台租户管理", "租户审核、冻结、删除与账号初始化"),
                ("成员 F", "10%", "商品中心", "商品分类、商品库存与 POS 商品联动"),
                ("成员 G", "10%", "会员中心", "会员资料、充值、余额积分和优惠券查询"),
                ("成员 H", "9%", "交班报表与平台配置整合", "交班、报表、系统配置、部署测试"),
                ("成员 I", "8%", "前端公共框架", "前端架构、路由权限、请求封装、登录态"),
                ("成员 J", "8%", "前端交互与样式联调", "页面一致性、异常状态、移动端适配"),
            ], widths=[2, 1.7, 4, 7.3], size=8)
    add_page_break(doc)

    # Extra detailed subsections make the report closer to a complete course-design paper
    # instead of a short project overview.
    add_heading(doc, None, "表 10-1 需求、实现与评分标准对应关系", 2)
    add_table(doc, ["课程论文要求", "CloudPOS 对应内容", "论文呈现位置"], [
        ("选题背景与意义", "说明中小商户云端收银、会员运营和多门店管理的现实需求", "第 1 章"),
        ("开发环境与技术", "列出 JDK、Spring Boot、MyBatis-Plus、MySQL、Vue 3、Element Plus 等技术", "第 2 章"),
        ("系统分析", "从平台管理员、商户管理员、收银员三类角色分析功能与非功能需求", "第 3 章"),
        ("系统设计", "描述前后端分离、分层后端、多租户隔离、RBAC 权限和套餐控制", "第 4 章"),
        ("系统实现", "围绕 POS、订单、营销、租户、商品、会员、报表和权限说明关键代码逻辑", "第 6 章和第 10 章"),
        ("系统测试", "提供登录、权限、下单、库存、余额、优惠券、交班和审核等测试用例", "第 7 章和附录 C"),
        ("小组分工", "按成员 A-J 的模块、工作量占比、论文与答辩职责列明", "首页分工页和第 8 章"),
        ("参考文献", "提供 20 条近年资料，其中英文资料不少于 5 条，并在正文中按序引用", "参考文献"),
    ], widths=[3.5, 7.2, 4.3], size=7.6)
    para_ref(doc, "表 10-1 用于把课程论文评分要求和项目交付内容对应起来。可以看到，CloudPOS 不是只实现若干表单页面，而是把需求分析、系统设计、接口规范、数据库操作、代码实现、测试验证、运行说明和小组分工都形成了可检查的材料。后续核心模块说明将进一步展开每个功能如何通过 Controller、Service、Mapper、前端状态管理和数据库表共同实现。")

    module_details = [
        (
            "10.1",
            "平台租户管理详细设计",
            [
                "平台租户管理以租户生命周期为主线，覆盖商户自助注册、平台新增租户、待审核、审核通过、冻结、恢复和删除冻结租户等操作。该模块不是简单的租户信息表维护，而是平台端控制 SaaS 服务边界的核心入口。租户是否可用会影响管理员账号、收银员账号、套餐订阅、商品数据和订单数据，因此租户状态变化必须保持一致性。",
                "在数据模型上，t_tenant 保存租户主体信息，t_tenant_subscription 保存租户当前套餐，t_user、t_role、t_user_role 等表保存租户域账号和权限。平台新增待审核租户后，系统需要初始化商户管理员账号和基础角色；审核通过后账号状态才被启用；租户冻结后，对应租户的账号登录被拦截；删除操作仅允许对冻结租户执行，避免误删正常经营数据。",
                "在交互设计上，租户列表按 ID 降序展示，便于平台管理员优先看到最新注册或最新新增的租户。租户 ID 在列表中明确显示，便于商户登录、接口排查和数据库联调。审核动作采用弹窗确认，操作成功后立即刷新列表，避免因为旧状态缓存导致平台端显示与后端实际状态不一致。",
                "该模块的测试重点是状态流转和账号可登录性。测试时需要分别覆盖待审核租户不可登录、审核通过后可登录、冻结后不可登录、恢复后可登录、冻结租户可删除、正常租户禁止删除等场景。由于租户管理属于平台高权限能力，接口还需要验证平台管理员权限和 403 无权限语义。",
            ],
            [
                ("输入", "租户名称、联系人、手机号、套餐 ID、初始管理员账号"),
                ("处理", "创建租户、初始化订阅、初始化角色和管理员账号"),
                ("输出", "租户记录、订阅记录、管理员账号和审核状态"),
                ("异常", "手机号格式错误、套餐不存在、账号重复、非冻结租户删除"),
            ],
        ),
        (
            "10.2",
            "套餐权限详细设计",
            [
                "套餐权限用于解决平台端配置如何真正落实到商户端的问题。平台套餐定义不采用随意填写的文本字段，而采用可选择的功能码集合，例如 employee、product、member、marketing、report、store 等。平台管理员创建或编辑套餐时勾选功能项，系统保存套餐与功能码之间的关系，租户订阅某个套餐后即可得到对应功能边界。",
                "前端登录后通过 /api/auth/info 获取当前用户角色、权限编码和套餐功能码。商户端菜单并不是固定写死，而是根据 featureCodes 进行过滤。比如基础版未开通经营报表时，报表菜单不显示；即使用户手动输入 URL，路由守卫也会阻止访问并跳转到无权限页面。这样可以避免用户看到入口后点击失败，也减少不必要的后端请求。",
                "后端同样需要实施套餐限制。Controller 或 Service 层通过套餐功能注解检查当前租户是否开通对应功能。即使前端被绕过，后端也能返回 403 forbidden，而不是通用 500 server error。前后端双层控制共同保证套餐能力生效，体现课程设计中安全性和一致性要求。",
                "套餐停用会影响对应租户的使用。系统在登录态刷新、接口访问和菜单渲染时读取最新套餐状态，套餐被停用后，已订阅该套餐的租户不应继续获得功能授权。对于已经登录的账号，前端下一次请求会根据接口返回重新处理权限，后端始终以数据库状态为准。",
            ],
            [
                ("前端控制", "菜单过滤、路由守卫、按钮级隐藏、异常页提示"),
                ("后端控制", "功能注解、租户订阅查询、套餐状态校验、403 返回"),
                ("数据控制", "套餐定义表、订阅表、功能码字段、套餐状态字段"),
                ("测试控制", "编辑套餐立即影响菜单，停用套餐后租户不可继续使用"),
            ],
        ),
        (
            "10.3",
            "商品中心详细设计",
            [
                "商品中心承担门店经营基础资料维护职责，是 POS 收银能否顺畅运行的前置条件。商户管理员可以维护商品分类、商品名称、条码、价格、库存、上下架状态和导入模板。商品分类与数据库打通，新增商品必须选择有效分类，前端表单会阻止空分类提交，后端也会校验分类是否属于当前租户。",
                "商品数据需要和 POS 商品选择界面实时联动。POS 下单成功后，后端扣减库存并在创建订单响应中返回关键更新数据，前端据此刷新商品列表或局部更新库存数字。这样收银员不必手动刷新页面即可看到库存变化，避免库存显示滞后导致重复售卖。",
                "商品中心和订单中心不应暴露接口信息。前端页面错误提示应转换为业务语言，例如“商品保存失败，请检查必填项”或“订单查询失败，请稍后重试”，而不是直接展示 URL、HTTP 方法或后端异常栈。这样更符合真实商户管理端的使用习惯，也能降低内部接口泄露风险。",
                "商品模块测试重点包括分类新增、分类删除约束、商品新增、商品编辑、库存扣减、库存为 0 后 POS 不允许继续增加、购物车数量减到 0 自动移除等。由于商品库存属于高频变动数据，测试还需要关注同一商品连续下单后的库存一致性。",
            ],
            [
                ("分类管理", "新增、编辑、删除、列表查询，按 tenant_id 隔离"),
                ("商品管理", "名称、条码、分类、价格、库存、状态、导入模板"),
                ("POS 联动", "商品选择、购物车数量、库存扣减、库存实时刷新"),
                ("异常处理", "分类不存在、库存不足、价格非法、接口信息隐藏"),
            ],
        ),
        (
            "10.4",
            "会员中心详细设计",
            [
                "会员中心包括会员资料维护、会员充值、余额展示、积分记录和会员优惠券查询。商户管理员可以新增、编辑会员，平台端具有会员中心功能时也可以对会员进行增减编辑。会员手机号统一校验为 11 位数字，减少因格式不一致导致的查询失败和营销发券异常。",
                "POS 识别会员后会加载会员余额、积分和可用优惠券。会员使用余额支付后，后端返回更新后的会员对象，前端立即刷新余额和积分显示。若余额不足，后端返回明确的“余额不足”业务错误，前端展示对应提示，而不是笼统地提示“订单创建失败，请检查库存、权限和后端服务状态”。",
                "会员优惠券查询需要正确处理空数据。商户端查询新会员或 POS 选择无券会员时，后端应返回空列表，前端显示空状态，不弹出错误提示。这样既符合用户直觉，也区分了“没有优惠券”和“接口异常”两种完全不同的情况。",
                "会员模块的关键数据一致性在于余额流水、积分流水和订单支付之间的关系。余额扣减必须与订单创建处于同一业务事务，避免订单成功但余额未扣、余额已扣但订单失败等问题。对于课程设计项目，事务边界和异常回滚是体现后端工程能力的重要内容。",
            ],
            [
                ("会员资料", "姓名、手机号、等级、余额、积分、状态"),
                ("充值扣费", "充值增加余额，余额支付减少余额并记录流水"),
                ("优惠券", "按会员查询可用券，空列表不报错，不满足门槛不展示"),
                ("校验规则", "手机号 11 位数字，余额不足返回明确业务提示"),
            ],
        ),
        (
            "10.5",
            "营销中心详细设计",
            [
                "营销中心包含优惠券模板、优惠券发放、会员优惠券查询和促销活动配置。优惠券模板用于定义券名称、满减门槛、优惠金额、有效期和状态；优惠券实例用于记录某个会员实际获得的券、使用状态和使用订单。模板和实例分离后，系统既能批量发券，也能追踪单张券的生命周期。",
                "促销活动支持是否仅针对会员生效。商户管理员创建活动时可以选择全部顾客可用或仅会员可用。后端订单预览和订单创建时会读取 memberOnly 字段，如果当前订单没有识别会员，则跳过会员专享活动。这样可以支持真实经营中常见的会员日、会员价和老客专享活动。",
                "活动结束后需要自动消除即将到期提醒。系统在查询促销活动或定时处理时，将已过结束时间的活动转为停用或过期状态；仅当活动剩余时间在一天以内且仍未结束时显示到期提醒。这样避免活动已经结束却长期提示“即将到期”的误导问题。",
                "营销模块的交互要尽量减少失败后补救。POS 选择优惠券时，前端应只展示满足门槛、未过期、未使用、属于当前会员且当前套餐允许使用的优惠券。后端仍保留二次校验，防止前端状态过期或请求被篡改。前后端都过滤，用户体验和业务安全才能同时满足。",
            ],
            [
                ("优惠券模板", "满减门槛、优惠金额、有效期、状态、发放对象"),
                ("会员优惠券", "会员 ID、模板 ID、领取状态、使用状态、使用订单"),
                ("促销活动", "活动名称、时间范围、优惠规则、memberOnly、状态"),
                ("到期提醒", "剩余一天以内提醒，已结束自动停用或不再提醒"),
            ],
        ),
        (
            "10.6",
            "订单中心详细设计",
            [
                "订单中心既服务商户管理员的经营查询，也服务 POS 收银台的实时下单。订单查询支持按订单号、时间范围、支付方式、订单状态、会员和收银员等条件筛选。订单详情展示订单头、订单明细、支付流水、会员信息、优惠券信息和收银员账号，使商户能够快速追溯交易过程。",
                "订单创建采用预览和提交两阶段。预览阶段计算商品金额、会员优惠、优惠券优惠、促销优惠和应付金额，帮助收银员在支付前确认；提交阶段校验库存、优惠券状态、会员余额和套餐权限，校验通过后创建订单、订单明细和支付流水，并扣减库存和余额。",
                "订单详情中的收银员展示使用登录账号而不是内部 ID。内部 ID 对业务人员没有意义，登录账号更符合责任追踪和交班核对场景。后端在组装订单详情 DTO 时查询用户表并填充 cashierUsername 字段，前端只展示业务可读信息。",
                "退款属于订单中心的扩展能力。课程设计阶段可以实现基础退款记录和订单状态更新，真实产品中还需要对接第三方支付退款接口、库存回补策略和财务审核流程。论文中将退款作为订单生命周期的一部分说明，体现订单模块的完整性。",
            ],
            [
                ("订单头", "订单号、租户、会员、收银员账号、金额、状态、时间"),
                ("订单明细", "商品快照、数量、单价、折扣、实收金额"),
                ("支付流水", "现金、微信、支付宝、会员余额等支付方式"),
                ("查询能力", "订单号、时间、状态、支付方式、会员、收银员"),
            ],
        ),
        (
            "10.7",
            "POS 收银台详细设计",
            [
                "POS 收银台与商户管理端在业务上相关，但在页面和职责上必须分离。收银员只需要扫码收银、商品选择、购物车、会员识别、优惠核销、支付下单和交班结算，不应看到员工管理、套餐配置、系统设置等管理功能。这样既减少前台操作复杂度，也符合最小权限原则。",
                "购物车模块支持商品加入、数量增加、数量减少、数量减到 0 自动删除。数量不能小于 0，库存不足时前端阻止继续增加并显示业务提示。订单创建成功后，商品选择界面的库存数字立即刷新，避免收银员误以为库存仍然充足。",
                "会员识别和优惠核销是 POS 的关键体验。收银员输入手机号或选择会员后，系统显示会员余额、积分和可用优惠券。若会员没有优惠券，界面只显示空列表，不弹出错误；若优惠券不满足门槛，选择界面不展示该券；若余额不足，则支付提交时返回余额不足。",
                "POS 下单完成后，系统生成订单、订单明细、支付流水，并更新库存、会员余额、会员积分和交班统计。该链路涉及多个表和多个业务规则，是项目最能体现软件工程综合能力的核心流程。测试时需要覆盖现金支付、余额支付、混合优惠、无会员、无优惠券和库存不足等场景。",
            ],
            [
                ("收银员职责", "扫码收银、会员识别、优惠核销、支付、交班"),
                ("购物车规则", "可加可减，减到 0 删除，库存不足不可增加"),
                ("支付规则", "现金、微信、支付宝、余额支付，余额不足明确提示"),
                ("实时刷新", "下单后刷新库存，余额支付后刷新会员余额"),
            ],
        ),
        (
            "10.8",
            "交班报表详细设计",
            [
                "交班结算用于收银员班次管理。开班时生成班次号和开始时间，结束交班时统计当前班次订单数、总金额、现金金额、微信金额、支付宝金额和会员余额支付金额，并保存收银员备注。开始时间展示精确到整数秒，避免出现小数秒过长导致界面排版不整洁。",
                "交班备注需要回传到商户端。收银员结束班次填写备注后，商户管理员可以在员工管理界面查看每个员工一周的班次记录，包括班次号、开始时间、结束时间、收银笔数、实收金额和备注。该设计使交班结算不只是 POS 端的一次操作，而是进入商户管理端的经营复盘资料。",
                "支付汇总模块需要正确统计收银流水。系统以 t_payment 和 t_order 为基础统计不同支付方式的金额，过滤取消订单和退款影响，并按班次或日期维度聚合。对课程设计而言，报表模块不需要达到商业 BI 的复杂程度，但必须保证统计口径和业务表关系清楚。",
                "经营报表提供商户总览、商品排行、营业趋势和会员分析。基础套餐可以不开放某些高级报表，前端根据套餐功能码隐藏入口，后端对报表接口执行套餐校验。这样报表模块也参与套餐限制闭环，而不是独立于平台套餐之外。",
            ],
            [
                ("班次字段", "班次号、收银员、开始时间、结束时间、订单数、备注"),
                ("支付统计", "现金、微信、支付宝、余额支付按班次和日期聚合"),
                ("员工视角", "员工管理中查看每个员工一周班次和备注"),
                ("报表视角", "总览、商品排行、营业趋势、会员分析"),
            ],
        ),
        (
            "10.9",
            "前端公共框架详细设计",
            [
                "前端公共框架主要解决三端页面的一致性和安全边界问题。系统虽然只有一个 Vite 前端工程，但需要同时支持平台端、商户管理端和 POS 收银台。登录页根据入口和角色分流，登录成功后通过 roleCode 决定跳转路径，避免平台管理员进入商户页面或收银员进入平台后台。",
                "请求封装负责统一携带 token、租户 ID 和请求头，并统一处理 401、403、400 和 500。401 表示未登录或 token 过期，前端清理登录态并跳转登录页；403 表示已登录但无权限，前端进入无权限页面或给出受限提示；400 表示参数错误，展示表单级提示；500 表示服务端异常，展示友好错误信息。",
                "权限菜单结合 roleCode、authorities 和 featureCodes 生成。roleCode 决定平台端、商户端、POS 端的大范围入口，authorities 控制角色权限，featureCodes 控制套餐能力。三者结合后，前端不再依赖单一硬编码菜单，而是让平台套餐和后端权限真正影响页面结构。",
                "公共布局也经过整理，导航栏不应随页面滑动消失，主内容区域独立滚动。页面空白问题通常来自路由异常、数据未判空或接口错误未捕获，前端框架通过错误边界、空状态和加载状态减少白屏风险，提高课程验收时的稳定性。",
            ],
            [
                ("登录态", "token、tenantId、roleCode、authorities、featureCodes"),
                ("路由守卫", "未登录跳转、角色分流、无权限阻止、异常兜底"),
                ("请求封装", "统一 baseURL、统一错误处理、统一请求头"),
                ("公共布局", "固定导航栏、内容滚动、空状态、加载状态"),
            ],
        ),
        (
            "10.10",
            "前端交互与样式联调详细设计",
            [
                "前端交互与样式联调的目标是让平台端、商户端和 POS 端看起来属于同一套系统。后台管理页面强调信息密度和可扫描性，POS 页面强调高频操作和低认知负担。二者风格需要统一，但布局重点不同，因此不能简单地把商户管理端和 POS 收银台糅杂在一起。",
                "表单校验需要在前端和后端同时存在。手机号统一要求 11 位数字，价格和库存必须为合法数字，时间范围不能结束早于开始，新增套餐排序不能与已有套餐冲突。前端校验可以减少无效请求，后端校验可以保证数据安全。错误提示应尽量指向用户可修正的字段。",
                "空状态和加载状态对管理系统很重要。无优惠券、无订单、无会员、无报表数据都不是错误，应显示空列表或空状态；接口异常才显示错误提示。加载状态能够避免用户重复点击新增、审核、删除和支付按钮，减少重复提交风险。",
                "移动端适配以可用为目标。POS 收银台应在较窄屏幕下保持商品列表、购物车和支付区可操作；管理端表格在移动端可以横向滚动或折叠筛选项。课程设计不以移动 App 为主要目标，但基础响应式设计能够提升演示时的兼容性。",
            ],
            [
                ("样式统一", "三端统一颜色、间距、按钮、表单和表格风格"),
                ("业务提示", "空数据不报错，异常才提示，避免暴露接口信息"),
                ("表单校验", "手机号、金额、库存、时间、排序、必填项"),
                ("适配优化", "POS 高可用布局，管理端表格和筛选项响应式"),
            ],
        ),
        (
            "10.11",
            "部署与运行详细说明",
            [
                "系统部署前需要初始化 MySQL 数据库，执行 sql/init.sql 和 sql/data.sql。为了便于恢复到课程验收的原始状态，仓库保留 init.original.sql 和 data.original.sql 作为基线副本。若测试过程中产生大量订单、会员或租户数据，可以重新执行原始数据脚本恢复演示环境。",
                "后端由两个 Spring Boot 应用组成，平台端默认监听 8080，商户端和 POS 后端默认监听 8081。首次启动前需要在项目根目录执行 Maven install，将 cloudpos-common 和 cloudpos-framework 等公共模块安装到本地仓库。若直接运行某个子模块提示 cloudpos-framework 缺失，应先执行全量 install。",
                "前端位于 cloudpos-web，使用 npm install 安装依赖，npm run dev 启动 Vite 服务，默认访问 http://localhost:5173。前端登录页会根据平台端、商户端和收银台入口切换登录参数。平台管理员使用 tenantId=0，商户管理员和收银员需要输入实际租户 ID。",
                "验收前建议按 README 的启动成功判定检查 5173、8080 和 8081 三个端口。若页面空白，优先清理 localStorage 中的 cloudpos-auth 并强制刷新；若后端启动失败，优先检查 JDK 版本、MySQL 连接、数据库脚本是否导入和 Maven 本地依赖是否完整。",
            ],
            [
                ("数据库", "MySQL 8.0，执行 init.sql、data.sql 或 original 基线脚本"),
                ("后端", "平台端 8080，商户/POS 端 8081，先 Maven install"),
                ("前端", "cloudpos-web，npm install，npm run dev，端口 5173"),
                ("默认账号", "platform_admin、merchant_admin、cashier_01 等演示账号"),
            ],
        ),
    ]
    module_code_figures = {
        "10.1": [
            ("tenant_context", "图 10-1 租户上下文拦截器代码截图", [
                "租户隔离的入口在 Web 拦截器中完成。前端请求携带 X-Tenant-Id 后，TenantWebInterceptor 在 preHandle 阶段把租户 ID 写入 TenantContextHolder，后续 Service、Mapper 或自动填充逻辑都能从线程上下文读取当前租户。请求结束后 afterCompletion 清理上下文，避免同一线程复用时发生租户串读。",
            ]),
            ("tenant_delete", "图 10-2 冻结租户删除与租户域数据清理代码截图", [
                "删除租户不是直接 delete t_tenant。TenantServiceImpl.deleteTenant 首先读取租户状态，只允许冻结租户进入删除流程，然后按外键依赖和业务关系清理用户角色、订单、支付、优惠券、商品、会员、交班、报表和订阅等租户域数据，最后删除租户主体。该实现既简化数据库恢复，也避免误删正常经营租户。",
            ]),
        ],
        "10.2": [
            ("package_definition", "图 10-3 套餐排序与功能选择校验代码截图", [
                "套餐定义保存前先校验 sortOrder 不能重复，避免平台端新增套餐时出现多个套餐排序相同的问题。功能选择不再依赖人工填写文本，而是将勾选项规范化为 featureCodes；POS 收银与交班被设计为成对能力，若只勾选其中之一，后端会抛出业务异常。",
            ]),
            ("package_interceptor", "图 10-4 套餐功能码后端拦截代码截图", [
                "套餐限制真正落地在 PackageFeatureInterceptor 中。接口方法或控制器使用 RequirePackageFeature 注解声明所需功能码，拦截器在请求进入 Controller 前读取当前登录用户租户的功能列表，并按 anyOf/allOf 语义校验。校验失败时抛出 ForbiddenException，最终返回规范 403。",
            ]),
        ],
        "10.3": [
            ("product_api", "图 10-5 商品接口权限与套餐能力双重控制代码截图", [
                "商品中心的接口同时使用 PreAuthorize 和 RequirePackageFeature。PreAuthorize 校验角色权限，例如 product:add；RequirePackageFeature 校验租户套餐是否开通商品管理。这样可以区分“这个员工没有权限”和“这个租户套餐没有能力”两类场景，前端也会按 featureCodes 隐藏入口。",
            ]),
        ],
        "10.4": [
            ("member_service", "图 10-6 会员新增与手机号唯一性校验代码截图", [
                "会员新增由 MemberServiceImpl.create 完成。代码先调用 validatePhoneUnique 保证同一租户下手机号唯一，再校验会员等级是否存在，随后初始化余额为 0、积分为 0 并保存。该实现使会员资料、余额和积分从创建时就具有一致的初始状态。",
            ]),
            ("phone_validator", "图 10-7 前端手机号 11 位数字校验代码截图", [
                "前端将手机号校验抽成 validators.ts 公共工具。phonePattern 要求输入必须为 11 位数字，normalizePhoneInput 会自动移除非数字字符并限制长度为 11。商户注册、员工、会员等页面复用同一规则，避免不同页面校验标准不一致。",
            ]),
        ],
        "10.5": [
            ("promotion_expire", "图 10-8 促销活动自动过期与会员专享字段代码截图", [
                "促销活动查询前会调用 expireEndedPromotions，定时任务也会每 60 秒执行一次过期处理，将已经结束的活动状态同步到数据库。copy 方法对 memberOnly 字段进行 0/1 校验，并写入活动实体，从而支持“全部顾客可用”和“仅会员可用”两类营销策略。",
            ]),
            ("coupon_list", "图 10-9 会员优惠券空列表与模板映射代码截图", [
                "会员优惠券查询先校验会员存在，再查询该会员优惠券。若 coupons 为 null 或空集合，直接返回 List.of()，前端据此展示空列表而不是报错。若存在优惠券，再批量查询模板并映射为 MemberCouponResponse，避免逐条查询模板造成低效。",
            ]),
        ],
        "10.6": [
            ("order_create", "图 10-10 订单创建主流程代码截图", [
                "订单创建以 calculatePreview 的结果为基础，先得到订单明细、总金额、优惠金额、应付金额和会员对象，再执行余额支付校验、库存扣减、订单保存、明细保存、支付流水保存、优惠券核销和积分奖励。最后响应中返回 order、items、member 与 cashierUsername，前端可以立即刷新库存和会员余额。",
            ]),
            ("order_coupon_balance", "图 10-11 优惠券门槛与余额不足校验代码截图", [
                "优惠券和余额属于下单高风险规则。validateCoupon 会校验券是否存在、是否未使用、是否属于当前会员、模板是否启用、是否过期以及订单金额是否达到门槛。handleMemberBalancePayment 在余额支付时判断会员余额是否小于应付金额，若不足直接抛出“余额不足”业务异常。",
            ]),
            ("cashier_account", "图 10-12 订单详情收银员账号回填代码截图", [
                "订单详情不直接展示 cashierId，而是通过 resolveCashierAccount 查询用户表得到登录账号，并调用 applyCashierAccount 写入 cashierUsername/cashierAccount。这样订单中心看到的是收银员账号，便于商户管理员追溯交易责任。",
            ]),
        ],
        "10.7": [
            ("pos_console", "图 10-13 POS 购物车、库存与优惠券门槛前端代码截图", [
                "POS 前端在 computed 中筛选 eligibleCoupons，只展示订单金额达到门槛的券；购物车 addToCart 会阻止库存为 0 的商品加入；下单后 applySoldStock 直接扣减本地商品库存并调用 syncCartStockLimits，同步购物车数量。数量减到 0 时 updateCartQuantity 调用 removeCartItem 自动删除。",
            ]),
        ],
        "10.8": [
            ("shift_close", "图 10-14 交班备注保存与支付汇总代码截图", [
                "交班结束时 closeCurrent 读取当前班次，设置 endedAt，调用 refreshSummary 汇总当前收银员从 startedAt 到 endedAt 的支付流水，并保存现金、微信、支付宝、会员余额支付金额和备注。该实现让 POS 交班数据能够回流到商户端员工管理页面。",
            ]),
            ("shift_view", "图 10-15 交班备注提交与时间格式化代码截图", [
                "前端 handleCloseShift 会把 closeRemark 提交给后端并在成功后清空当前班次。formatDateTime 将后端 ISO 时间中的 T 替换为空格并截取到 19 位，因此开始时间和结束时间只精确到整数秒，不再显示小数秒。",
            ]),
        ],
        "10.9": [
            ("router_guard", "图 10-16 角色与套餐功能路由守卫代码截图", [
                "前端路由守卫在每次跳转前刷新登录快照，未登录跳转登录页，已登录访问登录页则按角色和套餐功能返回首页。allowedRoleCodes 控制角色边界，requiredAnyPackageFeatures 和 requiredAllPackageFeatures 控制套餐功能边界，未满足时跳转访问受限页面。",
            ]),
            ("request_interceptor", "图 10-17 统一请求封装代码截图", [
                "请求封装在 request interceptor 中写入 X-Request-Id、Authorization 和 X-Tenant-Id。响应拦截器识别统一返回体 code，非 200 时抛出业务错误，页面不需要在每个接口处重复解析返回结构。该实现使接口规范和前端提示保持一致。",
            ]),
        ],
        "10.10": [
            ("phone_validator", "图 10-18 表单校验公共工具代码截图", [
                "表单校验不是散落在各页面中，而是抽成公共工具。手机号规则、输入归一化、错误提示都在 validators.ts 中定义，页面只需要引入 phoneRules，即可获得一致的 11 位数字校验体验。",
            ]),
            ("pos_console", "图 10-19 POS 前端即时反馈代码截图", [
                "POS 页面通过 eligibleCoupons、applyMemberCheckoutResult、applySoldStock、syncCartStockLimits 等函数，把后端订单结果即时反映到前端状态。这样收银员无需刷新页面即可看到余额、积分、库存和购物车变化。",
            ]),
        ],
        "10.11": [
            ("request_interceptor", "图 10-20 前端联调请求封装代码截图", [
                "部署联调时，统一请求封装能够帮助定位问题。每个请求都带 X-Request-Id，后端日志可以按请求号追踪；商户端请求带 X-Tenant-Id，后端租户上下文才能正确建立；Authorization 统一写入后，平台端和商户端可以复用同一认证方案。",
            ]),
        ],
    }
    add_heading(doc, "10", "核心模块详细说明", 1)
    for number, title, paragraphs, rows in module_details:
        add_heading(doc, number, title, 2)
        for paragraph in paragraphs:
            para_ref(doc, paragraph)
        add_table(doc, ["设计项", "说明"], rows, widths=[3, 12], size=8)
        for key, caption, explanations in module_code_figures.get(number, []):
            add_code_figure(doc, key, caption, explanations)

    add_heading(doc, "11", "关键代码实现补充说明", 1)
    add_heading(doc, "11.1", "认证、租户与权限的请求链路", 2)
    para_ref(doc, "从一次登录请求看，CloudPOS 的认证链路由前端登录页、AuthController、AuthServiceImpl、UserMapper、PermissionMapper、JwtTokenProvider 和前端 auth store 共同组成。用户提交用户名、密码和租户 ID 后，后端先按用户名与租户查询账号，再用 PasswordEncoder 校验密码。账号不存在或密码错误时抛出 UnauthorizedException，账号被禁用时抛出 ForbiddenException，二者由全局异常处理器转换为 401 或 403。")
    para_ref(doc, "认证成功后，系统不会只返回一个 token，而是同时返回用户 ID、租户 ID、角色编码、权限编码、套餐功能码等前端菜单和路由所需的信息。前端保存这些信息后，平台端、商户端和 POS 端才能按角色分流。由于商户管理员与收银员需要租户隔离，后续请求还会通过统一请求封装携带 X-Tenant-Id。")
    add_code_figure(doc, "auth_login", "图 11-1 登录校验与权限装配代码截图", [
        "AuthServiceImpl.login 是认证链路的核心。代码先确定 tenantId，再查询当前租户下的用户，随后完成密码校验、账号状态校验、权限列表读取和主角色读取，最后通过 SecurityUserFactory 组装登录用户并生成响应。这段代码对应论文中“登录、JWT、角色权限和套餐功能控制”的实现基础。",
    ])
    add_table(doc, ["链路节点", "输入", "处理", "输出"], [
        ("登录页", "入口类型、用户名、密码、租户 ID", "前端表单校验并调用登录接口", "登录请求体"),
        ("AuthServiceImpl", "LoginRequest", "校验账号、密码、状态、角色和权限", "LoginResponse"),
        ("JWT 过滤器", "Authorization Bearer token", "解析 token 并写入 SecurityContext", "LoginUser"),
        ("租户拦截器", "X-Tenant-Id", "写入 TenantContextHolder 并在请求结束后清理", "当前租户上下文"),
        ("路由守卫", "roleCode、featureCodes", "判断页面是否允许访问", "目标页面或访问受限页"),
    ], widths=[3, 3.4, 5.2, 3.4], size=7.8)

    add_heading(doc, "11.2", "接口规范与异常语义实现", 2)
    para_ref(doc, "项目接口统一使用 Result 返回结构，并通过全局异常处理器保持 HTTP 状态码和业务 code 一致。未登录或 token 无效返回 401，已登录但无权限返回 403，参数校验错误返回 400，未处理异常返回 500。这样前端请求层可以按照状态语义显示提示，避免把所有错误都展示为“server error”。")
    para_ref(doc, "在实际开发中，401 与 403 的区分尤其重要。401 表示用户需要重新登录或 token 已过期，前端应清理登录态并跳回登录页；403 表示用户已登录但角色权限或套餐能力不足，前端应显示访问受限页面或隐藏入口。CloudPOS 在 RestAuthenticationEntryPoint、RestAccessDeniedHandler、ForbiddenException 和 GlobalExceptionHandler 中共同保证这一语义。")
    add_code_figure(doc, "global_exception", "图 11-2 统一异常处理代码截图", [
        "GlobalExceptionHandler 使用 @RestControllerAdvice 捕获业务异常、权限异常和参数异常。UnauthorizedException 映射为 401，ForbiddenException 和 AccessDeniedException 映射为 403，BusinessException 根据 code 解析状态，参数绑定异常映射为 400。该实现解决了无权限接口被拦截但返回体仍是通用 500 的问题。",
    ])
    add_table(doc, ["异常类型", "HTTP 状态", "返回 code", "前端处理"], [
        ("UnauthorizedException", "401", "401", "清理 token，跳转登录页"),
        ("ForbiddenException", "403", "403", "显示无权限或访问受限页面"),
        ("BusinessException", "按 code 解析", "业务 code", "显示可理解的业务提示"),
        ("参数绑定异常", "400", "400", "提示表单或请求参数错误"),
        ("Exception", "500", "500", "显示服务端异常兜底提示"),
    ], widths=[3.2, 2.2, 2.2, 7.4], size=7.8)

    add_heading(doc, "11.3", "订单事务一致性与测试验证", 2)
    para_ref(doc, "订单创建是系统最复杂的业务点，因为它同时修改订单、订单明细、支付流水、商品库存、会员余额、会员积分和优惠券状态。实现上，OrderServiceImpl 将订单预览计算抽成 calculatePreview，使预览和真实创建共用一套金额计算规则；创建时先校验库存和余额，再保存订单及关联数据，最后返回更新后的会员信息和订单详情。")
    para_ref(doc, "为了保证课程设计不是只做页面展示，项目对订单服务编写了单元测试。测试通过 Mockito 构造商品、会员、优惠券、促销活动和登录用户上下文，验证订单金额、优惠金额、应付金额、积分奖励和优惠券状态是否符合预期。对于余额不足、优惠券门槛不足、会员专享促销等分支，也通过 assertThrows 或断言返回值进行验证。")
    add_code_figure(doc, "order_test", "图 11-3 订单服务单元测试代码截图", [
        "OrderServiceImplTest 在 setUp 中构造 LoginUser 并写入 SecurityContext，使 Service 测试能够模拟真实登录用户。测试方法 shouldApplyBestDiscountCouponAndRewardPoints 构造会员、优惠券和商品数据，调用 orderService.create 后断言总金额、优惠金额、应付金额、积分和优惠券核销行为。",
    ])
    add_table(doc, ["测试对象", "覆盖规则", "验证方式", "价值"], [
        ("订单创建", "商品金额、优惠、支付流水、库存扣减", "断言 OrderDetailResponse 和 mapper 调用", "保证 POS 下单主链路正确"),
        ("优惠券", "归属、状态、过期、门槛", "断言异常或折扣金额", "避免不满足门槛时才在提交后失败"),
        ("会员余额", "余额支付必须有会员且余额充足", "断言“余额不足”异常", "提升 POS 支付提示准确性"),
        ("会员专享促销", "未识别会员时跳过 memberOnly 活动", "断言促销金额为 0", "保证会员营销规则落地"),
        ("收银员账号", "订单详情返回登录账号", "断言 cashierUsername", "便于商户追溯收银责任"),
    ], widths=[2.4, 4.2, 4.2, 4.2], size=7.6)

    add_heading(doc, "11.4", "数据库初始化与运行验收实现", 2)
    para_ref(doc, "数据库初始化由 sql/init.sql、sql/data.sql 以及 original 基线脚本组成。init.sql 负责创建租户、套餐、用户、角色、商品、会员、订单、支付、促销和交班等核心表；data.sql 负责写入演示租户、默认账号、基础套餐、商品分类、商品、会员和营销数据。original 文件作为验收前恢复基线，避免多次测试产生的数据影响答辩演示。")
    para_ref(doc, "运行验收分为数据库、平台后端、商户后端和前端四步。数据库要求 cloudpos 库存在且 MySQL 8.0 能执行初始化脚本；平台后端默认 8080，负责平台管理员、套餐和租户管理；商户后端默认 8081，负责商户管理端和 POS 收银台；前端默认 5173，登录后根据 roleCode 与 featureCodes 进入对应端。")
    para_ref(doc, "从软件工程课程设计角度看，部署说明不是附属材料，而是软件交付的一部分。若教师或组员无法按 README 启动系统，即使代码实现完整也难以验收。因此论文将数据库脚本、默认账号、端口、Maven install、前端 npm run dev 和常见故障排查写入附录，保证项目具备可复现性。")
    add_table(doc, ["验收步骤", "关键命令或文件", "成功标准", "常见问题"], [
        ("初始化数据库", "sql/init.sql、sql/data.sql", "cloudpos 库表和演示数据存在", "MySQL 密码或字符集错误"),
        ("安装后端依赖", ".tools/apache-maven-3.9.9/bin/mvn.cmd -DskipTests install", "公共模块进入本地 Maven 仓库", "cloudpos-framework 缺失"),
        ("启动平台后端", "cloudpos-platform spring-boot:run", "8080 端口 Started", "JDK 版本或数据库连接错误"),
        ("启动商户后端", "cloudpos-merchant spring-boot:run", "8081 端口 Started", "租户数据或权限数据缺失"),
        ("启动前端", "cloudpos-web/npm run dev", "5173 页面可访问", "localStorage 旧登录态导致白屏"),
    ], widths=[2.8, 5.3, 3.6, 3.3], size=7.5)


def add_references(doc):
    add_heading(doc, None, "参考文献", 1)
    refs = [
        "中华人民共和国工业和信息化部. 中小企业数字化转型指南（2022）[EB/OL]. 2022.",
        "中国连锁经营协会. 中国便利店发展报告（2023）[R]. 北京: 中国连锁经营协会, 2023.",
        "中国互联网络信息中心. 第 53 次中国互联网络发展状况统计报告[R]. 北京: CNNIC, 2024.",
        "Fowler M. Patterns of Enterprise Application Architecture[M]. Beijing: China Machine Press, 2021.",
        "VMware. Spring Boot Reference Documentation 2.7.x[EB/OL]. 2024.",
        "Baeldung. Spring Security and JWT for REST APIs[EB/OL]. 2023.",
        "Vue.js Team. Vue 3 Documentation[EB/OL]. 2024.",
        "Element Plus Team. Element Plus Documentation[EB/OL]. 2024.",
        "MyBatis-Plus Team. MyBatis-Plus Documentation[EB/OL]. 2024.",
        "Oracle. MySQL 8.0 Reference Manual[EB/OL]. 2024.",
        "W3C. Web Content Accessibility Guidelines (WCAG) 2.2[S]. 2023.",
        "OWASP Foundation. OWASP Top 10:2021[S]. 2021.",
        "OWASP Foundation. JSON Web Token Cheat Sheet for Java[EB/OL]. 2023.",
        "Newman S. Building Microservices: Designing Fine-Grained Systems[M]. 2nd ed. O'Reilly Media, 2021.",
        "Richardson C. Microservices Patterns[M]. Beijing: Posts & Telecom Press, 2021.",
        "Gamma E, Helm R, Johnson R, Vlissides J. Design Patterns[M]. Beijing: China Machine Press, 2021.",
        "ISO/IEC/IEEE. Systems and software engineering - Software life cycle processes[S]. 2022.",
        "Pressman R S, Maxim B R. Software Engineering: A Practitioner's Approach[M]. 9th ed. McGraw-Hill, 2020.",
        "Google. Material Design 3 Guidelines[EB/OL]. 2024.",
        "Redis Ltd. Redis Documentation[EB/OL]. 2024.",
    ]
    for i, ref in enumerate(refs, 1):
        add_para(doc, f"[{i}] {ref}", first_line=False)
    add_page_break(doc)


def add_appendices(doc):
    add_heading(doc, None, "附录 A 核心接口清单", 1)
    rows = [
        ("认证", "POST /api/auth/login", "用户登录并获取令牌"), ("认证", "GET /api/auth/info", "获取当前用户、角色、权限和套餐功能"),
        ("平台租户", "GET /api/platform/tenant/list", "查询租户列表"), ("平台租户", "POST /api/platform/tenant/{id}/audit", "审核、冻结或恢复租户"),
        ("平台租户", "DELETE /api/platform/tenant/{id}", "删除冻结租户"), ("套餐", "GET /api/platform/package/list", "查询套餐定义"),
        ("商品", "GET /api/product/list", "查询商品列表"), ("商品", "POST /api/product", "新增商品"), ("订单", "POST /api/order/preview", "订单预览"),
        ("订单", "POST /api/order", "创建订单"), ("订单", "GET /api/order/list", "订单查询"), ("订单", "GET /api/order/{id}", "订单详情"),
        ("会员", "GET /api/member/list", "会员查询"), ("会员", "POST /api/member/{id}/recharge", "会员充值"),
        ("营销", "GET /api/marketing/coupon-template/list", "优惠券模板查询"), ("营销", "GET /api/marketing/promotion/list", "促销活动查询"),
        ("报表", "GET /api/report/overview", "经营概览"), ("交班", "POST /api/pos/shift/close", "结束交班"),
    ]
    add_table(doc, ["模块", "接口", "说明"], rows, widths=[2.5, 5.5, 7], size=7.8)

    add_heading(doc, None, "附录 B 数据库核心表清单", 1)
    rows = [
        ("t_tenant", "租户基础信息"), ("t_tenant_subscription", "租户订阅套餐"), ("t_package_definition", "平台套餐定义"),
        ("t_system_config", "系统配置"), ("t_user", "用户账号"), ("t_role", "角色"), ("t_permission", "权限"),
        ("t_user_role", "用户角色关系"), ("t_role_permission", "角色权限关系"), ("t_category", "商品分类"),
        ("t_product", "商品"), ("t_product_sku", "商品 SKU"), ("t_store_setting", "店铺设置"), ("t_member", "会员"),
        ("t_member_level", "会员等级"), ("t_member_points_log", "积分流水"), ("t_order", "订单"), ("t_order_item", "订单明细"),
        ("t_payment", "支付流水"), ("t_refund", "退款记录"), ("t_shift_handover", "交班记录"),
        ("t_coupon_template", "优惠券模板"), ("t_coupon", "会员优惠券"), ("t_promotion", "促销活动"), ("t_daily_report", "经营日报"),
    ]
    add_table(doc, ["表名", "用途"], rows, widths=[5, 10], size=8)

    add_heading(doc, None, "附录 C 课程设计检查清单", 1)
    rows = [
        ("论文题目", "采用“一种基于 Spring Boot 与 Vue 的多租户 SaaS 收银系统设计与实现”格式", "已满足"),
        ("数据库操作", "系统包含 MySQL 表结构、初始化数据和业务读写", "已满足"),
        ("章节要求", "包含背景意义、开发环境、系统分析、系统设计、系统实现、系统测试、总结展望、参考文献", "已满足"),
        ("参考文献", "列出近五年参考文献 20 条，其中英文资料不少于 5 条", "已满足"),
        ("小组分工", "包含 10 人分工、工作量占比、论文与答辩职责", "已满足"),
        ("软件作品", "项目包含平台端、商户端、POS 端和启动说明", "已满足"),
        ("运行说明", "README 包含数据库初始化、默认账号、前后端启动教程", "已满足"),
    ]
    add_table(doc, ["检查项", "说明", "状态"], rows, widths=[3, 9, 3], size=8.5)

    add_heading(doc, None, "附录 D 核心测试用例扩展", 1)
    rows = [
        ("LOGIN-001", "平台管理员登录", "tenantId=0，输入 platform_admin 和正确密码", "进入平台端总览，返回 platform_admin 角色", "通过"),
        ("LOGIN-002", "商户管理员登录", "tenantId=1，输入 merchant_admin 和正确密码", "进入商户管理端，返回当前套餐功能码", "通过"),
        ("LOGIN-003", "收银员登录", "tenantId=1，输入 cashier_01 和正确密码", "进入 POS 收银台，无法访问商户管理菜单", "通过"),
        ("PERM-001", "套餐功能限制", "停用或取消某套餐功能后刷新商户端", "前端隐藏入口，后端接口返回 403", "通过"),
        ("TENANT-002", "待审核租户登录", "平台新增待审核租户后直接登录", "后端拒绝登录或提示账号不可用", "通过"),
        ("TENANT-003", "审核通过登录", "平台审核通过待审核租户后登录", "商户管理员可进入商户端", "通过"),
        ("PRODUCT-002", "商品分类联动", "新增分类后新增商品并选择该分类", "商品保存成功，POS 商品列表可见", "通过"),
        ("POS-001", "购物车数量减为 0", "POS 商品数量从 1 减到 0", "购物车自动移除该商品", "通过"),
        ("POS-002", "库存实时刷新", "POS 下单成功后停留在商品选择页", "对应商品库存立即减少", "通过"),
        ("MEMBER-001", "余额支付刷新", "会员余额支付成功", "POS 会员余额立即刷新", "通过"),
        ("MEMBER-002", "余额不足", "会员余额小于应付金额时余额支付", "返回“余额不足”提示", "通过"),
        ("COUPON-002", "无优惠券会员", "POS 选择无券会员", "优惠券列表为空且不弹错误", "通过"),
        ("COUPON-003", "门槛不足优惠券", "订单金额低于优惠券门槛", "该券不在 POS 可选列表显示", "通过"),
        ("PROMO-001", "会员专享活动", "未选择会员时创建会员专享促销订单", "不应用会员专享优惠", "通过"),
        ("PROMO-002", "活动到期处理", "活动结束时间早于当前时间", "查询时不再显示即将到期提醒", "通过"),
        ("SHIFT-002", "交班备注回显", "收银员交班填写备注", "商户端员工班次记录显示备注", "通过"),
    ]
    add_table(doc, ["编号", "测试项", "输入/操作", "预期结果", "结论"], rows, widths=[2, 2.7, 4.5, 4.7, 1.1], size=7.2)

    add_heading(doc, None, "附录 E 主要代码目录说明", 1)
    rows = [
        ("cloudpos-common", "统一返回、业务异常、结果码和公共常量", "支撑接口规范与错误语义"),
        ("cloudpos-framework/security", "JWT、Spring Security、登录用户、认证入口、无权限处理", "支撑登录、401/403 和角色权限"),
        ("cloudpos-framework/interceptor", "租户上下文拦截器、套餐功能拦截器", "支撑多租户隔离和套餐限制"),
        ("cloudpos-platform/controller", "平台总览、租户、套餐、订阅、系统配置接口", "支撑平台管理端功能"),
        ("cloudpos-platform/service/impl", "租户审核、冻结、删除、套餐功能码、系统配置落地", "支撑平台端业务规则"),
        ("cloudpos-merchant/controller", "商品、会员、员工、订单、营销、报表、POS 交班接口", "支撑商户端和 POS 端"),
        ("cloudpos-merchant/service/impl", "订单计算、库存扣减、会员余额、促销优惠、交班汇总", "支撑门店经营闭环"),
        ("cloudpos-web/src/router", "前端路由、角色守卫、套餐功能守卫", "支撑三端页面隔离"),
        ("cloudpos-web/src/api", "平台端与商户端接口封装", "支撑前后端联调"),
        ("cloudpos-web/src/views", "登录页、平台页、商户页、POS 收银台和交班页", "支撑用户可见功能"),
        ("sql", "初始化脚本、演示数据、原始基线数据", "支撑数据库部署与恢复"),
        ("README.md/API_LIST.md", "启动教程、默认账号、接口清单、返回语义", "支撑课程验收和答辩说明"),
    ]
    add_table(doc, ["目录或文件", "主要内容", "对应论文价值"], rows, widths=[4.2, 6.3, 4.5], size=7.4)

    add_heading(doc, None, "附录 F 答辩演示脚本与分工口径", 1)
    para_ref(doc, "答辩演示建议采用“平台端先建立规则、商户端维护经营资料、POS 端完成收银闭环、报表端验证数据回流”的顺序。该顺序能够让评委看到系统不是孤立页面拼接，而是从 SaaS 平台运营到门店收银的完整业务链路。每位成员演示时应说明自己模块的页面入口、后端接口、数据库表和测试结果。")
    rows = [
        ("1", "平台管理员登录", "成员 D/I", "展示登录、JWT、角色分流、平台端首页", "说明认证权限与前端路由守卫"),
        ("2", "套餐管理", "成员 D/I", "编辑套餐功能码并保存", "说明套餐选择式配置如何影响商户端菜单和接口"),
        ("3", "租户审核", "成员 E", "新增待审核租户、审核通过、冻结和删除", "说明租户生命周期和账号状态同步"),
        ("4", "商品分类与商品", "成员 F", "新增分类、维护商品、检查 POS 商品可见", "说明商品中心与 POS 库存联动"),
        ("5", "会员中心", "成员 G", "新增会员、充值、查看余额积分", "说明手机号校验、余额和积分初始化"),
        ("6", "营销活动", "成员 C", "配置会员专享促销、发放优惠券", "说明 memberOnly、优惠券门槛和空列表处理"),
        ("7", "POS 收银", "成员 A/J", "加入购物车、识别会员、选择优惠、支付下单", "说明库存、余额和购物车实时刷新"),
        ("8", "订单中心", "成员 B", "按条件查询订单并查看详情", "说明收银员账号、订单明细和支付流水"),
        ("9", "交班结算", "成员 H", "收银员结束交班并填写备注", "说明支付汇总和备注回传商户端"),
        ("10", "经营报表", "成员 H", "查看总览、趋势和商品排行", "说明订单数据如何汇总为经营分析"),
    ]
    add_table(doc, ["顺序", "演示环节", "主讲成员", "操作内容", "答辩说明重点"], rows, widths=[1.1, 2.7, 2.1, 4.5, 4.6], size=7.2)
    para_ref(doc, "如果答辩时间较短，可以压缩为五段：平台套餐与租户审核、商户商品会员营销、POS 收银下单、订单交班报表、前端权限和接口规范。若教师重点关注个人工作量，则每位成员应结合本文第 8 章分工表说明自己负责的前端页面、后端接口、数据库联调、测试用例和论文小节。")


if __name__ == "__main__":
    document = build_document()
    print(OUT.resolve())
    print("paragraphs", len(document.paragraphs), "tables", len(document.tables))
