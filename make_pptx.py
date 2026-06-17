"""
Generator PowerPoint: GymApp – Aplikasi Manajemen Latihan Gym
Desain: biru modern, minimalis, rasio 16:9
"""

from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN
from pptx.util import Inches, Pt
import copy

# ── Palet Warna ───────────────────────────────────────────────────────────────
BLUE_DARK   = RGBColor(0x0D, 0x2B, 0x4E)   # #0D2B4E  – biru tua (header bg)
BLUE_MID    = RGBColor(0x1A, 0x56, 0xDB)   # #1A56DB  – biru medium (aksen)
BLUE_LIGHT  = RGBColor(0xDB, 0xEA, 0xFE)   # #DBEAFE  – biru muda (highlight)
BLUE_PALE   = RGBColor(0xEF, 0xF6, 0xFF)   # #EFF6FF  – latar putih-biru
WHITE       = RGBColor(0xFF, 0xFF, 0xFF)
GRAY_TEXT   = RGBColor(0x44, 0x55, 0x66)
GRAY_LIGHT  = RGBColor(0xE5, 0xE7, 0xEB)
ACCENT_CYAN = RGBColor(0x06, 0xB6, 0xD4)   # #06B6D4  – cyan aksen
ACCENT_GRN  = RGBColor(0x10, 0xB9, 0x81)   # #10B981  – hijau aksen

# ── Ukuran Slide 16:9 ─────────────────────────────────────────────────────────
W = Inches(13.33)
H = Inches(7.5)

prs = Presentation()
prs.slide_width  = W
prs.slide_height = H

BLANK = prs.slide_layouts[6]   # layout kosong

# ══════════════════════════════════════════════════════════════════════════════
# Helper functions
# ══════════════════════════════════════════════════════════════════════════════

def add_rect(slide, x, y, w, h, fill_rgb=None, line_rgb=None, line_pt=0):
    from pptx.util import Emu
    shape = slide.shapes.add_shape(1, x, y, w, h)  # MSO_SHAPE_TYPE.RECTANGLE = 1
    fill = shape.fill
    if fill_rgb:
        fill.solid()
        fill.fore_color.rgb = fill_rgb
    else:
        fill.background()
    line = shape.line
    if line_rgb:
        line.color.rgb = line_rgb
        line.width = Pt(line_pt)
    else:
        line.fill.background()
    return shape

def add_text_box(slide, text, x, y, w, h,
                 font_size=18, bold=False, italic=False,
                 color=WHITE, align=PP_ALIGN.LEFT,
                 wrap=True, font_name="Calibri"):
    txBox = slide.shapes.add_textbox(x, y, w, h)
    tf = txBox.text_frame
    tf.word_wrap = wrap
    p = tf.paragraphs[0]
    p.alignment = align
    run = p.add_run()
    run.text = text
    run.font.size = Pt(font_size)
    run.font.bold = bold
    run.font.italic = italic
    run.font.color.rgb = color
    run.font.name = font_name
    return txBox

def add_bullet_box(slide, items, x, y, w, h,
                   font_size=16, color=GRAY_TEXT,
                   bullet_color=BLUE_MID, title=None,
                   title_size=18, title_color=BLUE_DARK,
                   line_spacing=1.2):
    from pptx.util import Pt
    from pptx.oxml.ns import qn
    from lxml import etree

    txBox = slide.shapes.add_textbox(x, y, w, h)
    tf = txBox.text_frame
    tf.word_wrap = True

    if title:
        p0 = tf.paragraphs[0]
        p0.alignment = PP_ALIGN.LEFT
        r0 = p0.add_run()
        r0.text = title
        r0.font.size = Pt(title_size)
        r0.font.bold = True
        r0.font.color.rgb = title_color
        r0.font.name = "Calibri"

    for i, item in enumerate(items):
        p = tf.add_paragraph() if (title or i > 0) else tf.paragraphs[0]
        if title or i > 0:
            p = tf.add_paragraph()
        p.alignment = PP_ALIGN.LEFT
        r = p.add_run()
        r.text = f"  ●  {item}"
        r.font.size = Pt(font_size)
        r.font.color.rgb = color
        r.font.name = "Calibri"
    return txBox

def make_slide(prs, title_text, subtitle_text=None):
    """Create blank slide with blue header bar."""
    slide = prs.slides.add_slide(BLANK)

    # Header bar
    add_rect(slide, 0, 0, W, Inches(1.3), fill_rgb=BLUE_DARK)

    # Accent bar bottom of header
    add_rect(slide, 0, Inches(1.3), W, Inches(0.06), fill_rgb=BLUE_MID)

    # Slide title
    add_text_box(slide, title_text,
                 Inches(0.5), Inches(0.2), Inches(12), Inches(0.9),
                 font_size=30, bold=True, color=WHITE, align=PP_ALIGN.LEFT)

    # Background
    add_rect(slide, 0, Inches(1.36), W, H - Inches(1.36), fill_rgb=BLUE_PALE)

    if subtitle_text:
        add_text_box(slide, subtitle_text,
                     Inches(0.5), Inches(1.45), Inches(12), Inches(0.5),
                     font_size=14, color=BLUE_MID, italic=True)

    return slide


def code_box(slide, code_text, x, y, w, h, bg=RGBColor(0x1E, 0x29, 0x3B)):
    """Dark code block."""
    add_rect(slide, x, y, w, h, fill_rgb=bg)
    add_rect(slide, x, y, w, Inches(0.03), fill_rgb=BLUE_MID)  # top accent
    txBox = slide.shapes.add_textbox(x + Inches(0.15), y + Inches(0.1),
                                     w - Inches(0.3), h - Inches(0.2))
    tf = txBox.text_frame
    tf.word_wrap = True
    for i, line in enumerate(code_text.split("\n")):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        r = p.add_run()
        r.text = line
        r.font.size = Pt(11)
        r.font.name = "Consolas"
        r.font.color.rgb = RGBColor(0xE2, 0xE8, 0xF0)
    return txBox


def info_card(slide, icon_text, title, body, x, y, w=Inches(3.8), h=Inches(1.8)):
    """Small info card with icon, title, body."""
    add_rect(slide, x, y, w, h, fill_rgb=WHITE,
             line_rgb=BLUE_LIGHT, line_pt=1)
    add_rect(slide, x, y, Inches(0.08), h, fill_rgb=BLUE_MID)
    add_text_box(slide, icon_text, x + Inches(0.15), y + Inches(0.1),
                 Inches(0.6), Inches(0.55), font_size=24, color=BLUE_MID)
    add_text_box(slide, title, x + Inches(0.15), y + Inches(0.55),
                 w - Inches(0.25), Inches(0.4),
                 font_size=13, bold=True, color=BLUE_DARK)
    add_text_box(slide, body, x + Inches(0.15), y + Inches(0.95),
                 w - Inches(0.25), h - Inches(1.05),
                 font_size=11, color=GRAY_TEXT, wrap=True)


def arrow_right(slide, x, y, color=BLUE_MID):
    """Simple right arrow connector."""
    add_rect(slide, x, y + Inches(0.12), Inches(0.35), Inches(0.06), fill_rgb=color)
    # arrowhead using tiny rect
    add_rect(slide, x + Inches(0.28), y + Inches(0.04), Inches(0.1), Inches(0.22), fill_rgb=color)


def flow_box(slide, label, x, y, w=Inches(2.0), h=Inches(0.55),
             bg=BLUE_MID, txt_color=WHITE, font_size=12):
    add_rect(slide, x, y, w, h, fill_rgb=bg)
    add_text_box(slide, label, x, y, w, h,
                 font_size=font_size, bold=True, color=txt_color,
                 align=PP_ALIGN.CENTER)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 1 – Cover
# ══════════════════════════════════════════════════════════════════════════════
slide = prs.slides.add_slide(BLANK)

# Full dark bg
add_rect(slide, 0, 0, W, H, fill_rgb=BLUE_DARK)

# Decorative gradient strip left
add_rect(slide, 0, 0, Inches(0.5), H, fill_rgb=BLUE_MID)
add_rect(slide, Inches(0.5), 0, Inches(0.12), H, fill_rgb=ACCENT_CYAN)

# Right accent rectangle
add_rect(slide, W - Inches(3.2), 0, Inches(3.2), H,
         fill_rgb=RGBColor(0x0A, 0x1E, 0x3F))

# Gym dumbbell ASCII icon inside right panel
add_text_box(slide, "🏋️", W - Inches(2.8), Inches(1.2), Inches(2.5), Inches(2.5),
             font_size=90, color=BLUE_LIGHT, align=PP_ALIGN.CENTER)
add_text_box(slide, "FITNESS TRACKER", W - Inches(2.8), Inches(3.7), Inches(2.5), Inches(0.5),
             font_size=11, bold=True, color=ACCENT_CYAN, align=PP_ALIGN.CENTER)

# Main text
add_text_box(slide, "GymApp",
             Inches(0.8), Inches(1.5), Inches(9), Inches(1.4),
             font_size=60, bold=True, color=WHITE, align=PP_ALIGN.LEFT)
add_text_box(slide, "Aplikasi Manajemen Latihan Gym",
             Inches(0.8), Inches(3.0), Inches(9), Inches(0.7),
             font_size=24, color=BLUE_LIGHT, align=PP_ALIGN.LEFT)

# Separator line
add_rect(slide, Inches(0.8), Inches(3.8), Inches(5), Inches(0.04), fill_rgb=ACCENT_CYAN)

# Sub info
add_text_box(slide, "Pemrograman Perangkat Bergerak B  •  Final Project",
             Inches(0.8), Inches(3.95), Inches(9), Inches(0.4),
             font_size=13, color=BLUE_LIGHT, align=PP_ALIGN.LEFT)
add_text_box(slide, "Kelompok V  •  2024 / 2025",
             Inches(0.8), Inches(4.45), Inches(9), Inches(0.4),
             font_size=13, color=RGBColor(0xA0, 0xBC, 0xDA), align=PP_ALIGN.LEFT)

# Tech tags
tags = ["Kotlin", "Jetpack Compose", "Room DB", "MVVM", "Material 3"]
for i, tag in enumerate(tags):
    tx = Inches(0.8) + i * Inches(2.1)
    add_rect(slide, tx, Inches(5.8), Inches(1.9), Inches(0.4),
             fill_rgb=RGBColor(0x1A, 0x56, 0xDB))
    add_text_box(slide, tag, tx, Inches(5.8), Inches(1.9), Inches(0.4),
                 font_size=11, bold=True, color=WHITE, align=PP_ALIGN.CENTER)

# Page number placeholder
add_text_box(slide, "01 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 2 – Latar Belakang
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Latar Belakang", "Mengapa aplikasi gym digital dibutuhkan?")
add_text_box(slide, "02 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

# Three cards
cards = [
    ("📈", "Tren Fitness Digital",
     "Pengguna gym meningkat 40% pasca pandemi. Kebutuhan tracking latihan secara digital semakin tinggi."),
    ("📋", "Manajemen Manual Tidak Efisien",
     "Buku catatan latihan mudah hilang, sulit dianalisis, dan tidak praktis dibawa ke gym."),
    ("📊", "Data-Driven Training",
     "Atlet modern membutuhkan data volume, set, dan reps untuk mengoptimalkan progress latihan."),
]
for i, (icon, title, body) in enumerate(cards):
    cx = Inches(0.5) + i * Inches(4.3)
    info_card(slide, icon, title, body, cx, Inches(1.7), w=Inches(4.1), h=Inches(2.2))

# Bottom highlight
add_rect(slide, Inches(0.5), Inches(4.2), W - Inches(1.0), Inches(1.5),
         fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
add_text_box(slide,
    "GymApp hadir sebagai solusi digital berbasis Android untuk mencatat, mengelola,\n"
    "dan menganalisis aktivitas latihan gym secara personal dan terstruktur.",
    Inches(0.7), Inches(4.3), W - Inches(1.4), Inches(1.3),
    font_size=15, color=BLUE_DARK, bold=False, align=PP_ALIGN.CENTER)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 3 – Permasalahan
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Permasalahan", "Tantangan yang dihadapi penggiat gym")
add_text_box(slide, "03 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

problems = [
    ("❶", "Tidak ada catatan terstruktur untuk rencana latihan (workout plan) per sesi"),
    ("❷", "Sulit melacak jumlah set & reps yang telah diselesaikan selama latihan berlangsung"),
    ("❸", "Tidak ada visualisasi progress volume latihan mingguan per exercise"),
    ("❹", "Tidak ada manajemen akun personal – data latihan bercampur antar pengguna"),
    ("❺", "Aplikasi gym yang ada terlalu kompleks atau membutuhkan koneksi internet"),
]
for i, (num, text) in enumerate(problems):
    y = Inches(1.6) + i * Inches(0.95)
    add_rect(slide, Inches(0.5), y, Inches(0.55), Inches(0.65),
             fill_rgb=BLUE_MID)
    add_text_box(slide, num, Inches(0.5), y, Inches(0.55), Inches(0.65),
                 font_size=16, bold=True, color=WHITE, align=PP_ALIGN.CENTER)
    add_rect(slide, Inches(1.15), y, W - Inches(1.65), Inches(0.65),
             fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
    add_text_box(slide, text, Inches(1.3), y, W - Inches(1.8), Inches(0.65),
                 font_size=14, color=BLUE_DARK)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 4 – Tujuan Aplikasi
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Tujuan Aplikasi", "Apa yang ingin dicapai oleh GymApp?")
add_text_box(slide, "04 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

goals = [
    ("🎯", "Workout Plan",     "Membuat, mengedit, dan menghapus rencana latihan dengan daftar exercise yang dapat dikustomisasi"),
    ("⚡", "Live Session",     "Melakukan latihan secara real-time dengan tracking set yang telah diselesaikan dan progress bar"),
    ("📜", "History & Log",   "Menyimpan riwayat setiap sesi latihan lengkap dengan durasi dan detail exercise"),
    ("📊", "Volume Stats",    "Menampilkan statistik volume latihan mingguan per exercise menggunakan SQL aggregation"),
    ("👤", "Manajemen User",  "Registrasi, login, dan edit profil pengguna dengan autentikasi SHA-256 offline"),
]
for i, (icon, title, body) in enumerate(goals):
    col = i % 2
    row = i // 2
    cx = Inches(0.5) + col * Inches(6.4)
    cy = Inches(1.7) + row * Inches(2.1)
    w = Inches(6.1) if col == 0 else Inches(6.1)
    add_rect(slide, cx, cy, Inches(6.1), Inches(1.85),
             fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
    add_rect(slide, cx, cy, Inches(0.08), Inches(1.85), fill_rgb=BLUE_MID)
    add_text_box(slide, icon, cx + Inches(0.15), cy + Inches(0.1), Inches(0.55), Inches(0.55),
                 font_size=22, color=BLUE_MID)
    add_text_box(slide, title, cx + Inches(0.15), cy + Inches(0.65), Inches(5.5), Inches(0.35),
                 font_size=14, bold=True, color=BLUE_DARK)
    add_text_box(slide, body, cx + Inches(0.15), cy + Inches(1.05), Inches(5.5), Inches(0.75),
                 font_size=11, color=GRAY_TEXT, wrap=True)

# 5th item centered bottom
if len(goals) == 5:
    cx = Inches(3.6)
    cy = Inches(5.95)
    add_rect(slide, cx, cy, Inches(6.1), Inches(1.0),
             fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
    add_rect(slide, cx, cy, Inches(0.08), Inches(1.0), fill_rgb=ACCENT_CYAN)
    add_text_box(slide, goals[4][0], cx + Inches(0.15), cy + Inches(0.05), Inches(0.55), Inches(0.5),
                 font_size=22, color=ACCENT_CYAN)
    add_text_box(slide, goals[4][1], cx + Inches(0.75), cy + Inches(0.05), Inches(5.0), Inches(0.4),
                 font_size=14, bold=True, color=BLUE_DARK)
    add_text_box(slide, goals[4][2], cx + Inches(0.75), cy + Inches(0.5), Inches(5.0), Inches(0.45),
                 font_size=11, color=GRAY_TEXT)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 5 – Teknologi yang Digunakan
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Teknologi yang Digunakan", "Stack teknologi modern Android")
add_text_box(slide, "05 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

techs = [
    ("🟣", "Kotlin",            "Bahasa pemrograman utama",              "v2.0 • JVM 11"),
    ("🟢", "Jetpack Compose",   "Framework UI deklaratif modern",        "BOM 2024.x"),
    ("🔵", "Room Database",     "ORM SQLite berbasis annotation",        "v2.6"),
    ("🟡", "Navigation Compose","Navigasi antar screen berbasis route",  "v2.7"),
    ("🔴", "Material 3",        "Design system & komponen UI",           "Material You"),
    ("⚪", "ViewModel + Flow",  "State management reaktif (Kotlin Flow)","Lifecycle 2.7"),
]
cols = 3
for i, (icon, name, desc, ver) in enumerate(techs):
    col = i % cols
    row = i // cols
    cx = Inches(0.4) + col * Inches(4.3)
    cy = Inches(1.7) + row * Inches(2.3)
    # Card
    add_rect(slide, cx, cy, Inches(4.0), Inches(2.05),
             fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
    # Top color bar
    colors_bar = [BLUE_MID, ACCENT_GRN, BLUE_MID, RGBColor(0xF5, 0x9E, 0x0B),
                  RGBColor(0xEF, 0x44, 0x44), GRAY_TEXT]
    add_rect(slide, cx, cy, Inches(4.0), Inches(0.07), fill_rgb=colors_bar[i])
    add_text_box(slide, icon, cx + Inches(0.1), cy + Inches(0.1), Inches(0.5), Inches(0.5),
                 font_size=22)
    add_text_box(slide, name, cx + Inches(0.65), cy + Inches(0.12), Inches(3.1), Inches(0.4),
                 font_size=14, bold=True, color=BLUE_DARK)
    add_text_box(slide, desc, cx + Inches(0.1), cy + Inches(0.65), Inches(3.7), Inches(0.6),
                 font_size=11, color=GRAY_TEXT)
    add_rect(slide, cx + Inches(0.1), cy + Inches(1.35), Inches(1.5), Inches(0.35),
             fill_rgb=BLUE_LIGHT)
    add_text_box(slide, ver, cx + Inches(0.1), cy + Inches(1.35), Inches(1.5), Inches(0.35),
                 font_size=10, bold=True, color=BLUE_MID, align=PP_ALIGN.CENTER)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 6 – Arsitektur Sistem MVVM
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Arsitektur Sistem", "Pola MVVM (Model – View – ViewModel)")
add_text_box(slide, "06 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

# MVVM Diagram horizontal
layers = [
    (BLUE_PALE,  BLUE_MID,    "VIEW",       "Jetpack Compose\nScreens.kt",
     ["LoginScreen", "MainScaffold", "WorkoutScreen", "PlanEditorScreen"]),
    (WHITE,      ACCENT_CYAN, "VIEWMODEL",  "GymViewModel.kt",
     ["StateFlow<T>", "viewModelScope", "PlanEditorState", "WorkoutSessionState"]),
    (BLUE_PALE,  ACCENT_GRN,  "REPOSITORY", "GymRepository.kt",
     ["register() / login()", "savePlan()", "finishWorkout()", "observeVolumeStats()"]),
    (WHITE,      BLUE_DARK,   "DATA LAYER", "Room + DAO",
     ["GymDatabase", "GymDao", "6 Entity Tables", "SQL Queries"]),
]
box_w = Inches(2.8)
box_h = Inches(4.2)
for i, (bg, accent, layer, subtitle, items) in enumerate(layers):
    cx = Inches(0.3) + i * Inches(3.2)
    cy = Inches(1.55)
    add_rect(slide, cx, cy, box_w, box_h, fill_rgb=bg, line_rgb=BLUE_LIGHT, line_pt=1)
    add_rect(slide, cx, cy, box_w, Inches(0.07), fill_rgb=accent)
    add_text_box(slide, layer, cx, cy + Inches(0.12), box_w, Inches(0.45),
                 font_size=15, bold=True, color=accent, align=PP_ALIGN.CENTER)
    add_text_box(slide, subtitle, cx, cy + Inches(0.6), box_w, Inches(0.45),
                 font_size=10, color=GRAY_TEXT, align=PP_ALIGN.CENTER, italic=True)
    add_rect(slide, cx + Inches(0.1), cy + Inches(1.1), box_w - Inches(0.2), Inches(0.02),
             fill_rgb=BLUE_LIGHT)
    for j, item in enumerate(items):
        add_rect(slide, cx + Inches(0.1), cy + Inches(1.25) + j * Inches(0.65),
                 box_w - Inches(0.2), Inches(0.5), fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
        add_text_box(slide, item, cx + Inches(0.15), cy + Inches(1.25) + j * Inches(0.65),
                     box_w - Inches(0.3), Inches(0.5),
                     font_size=10, color=BLUE_DARK)

# Arrows between boxes
for i in range(3):
    ax = Inches(0.3) + i * Inches(3.2) + box_w + Inches(0.05)
    ay = Inches(1.55) + box_h / 2 - Inches(0.15)
    add_text_box(slide, "⇄", ax, ay, Inches(0.3), Inches(0.35),
                 font_size=14, bold=True, color=BLUE_MID, align=PP_ALIGN.CENTER)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 7 – Struktur Database
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Struktur Database", "6 tabel Room Database dengan relasi Foreign Key")
add_text_box(slide, "07 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

tables = [
    ("users", ["id (PK)", "email (UNIQUE)", "username (UNIQUE)", "passwordHash", "dateOfBirth", "createdAt / updatedAt"],
     BLUE_MID),
    ("exercises", ["id (PK)", "name", "displayImage (Res ID)", "displayImageType"],
     ACCENT_CYAN),
    ("workout_plans", ["id (PK)", "name", "createdAt / modifiedAt", "users_id (FK → users)"],
     ACCENT_GRN),
    ("workout_plans_exercises", ["workout_plans_id (PK, FK)", "exercises_id (PK, FK)", "type / sets / reps / weights"],
     RGBColor(0xF5, 0x9E, 0x0B)),
    ("workout_logs", ["id (PK)", "name", "duration", "completeAt", "users_id (FK → users)"],
     RGBColor(0xEC, 0x48, 0x99)),
    ("workout_logs_exercises", ["workout_logs_id (PK, FK)", "exercises_id (PK, FK)", "type / setsCompleted / reps / weights"],
     RGBColor(0xA8, 0x55, 0xF7)),
]

cols = 3
for i, (tname, cols_list, accent) in enumerate(tables):
    col = i % cols
    row = i // cols
    cx = Inches(0.4) + col * Inches(4.3)
    cy = Inches(1.6) + row * Inches(2.7)
    bw, bh = Inches(4.0), Inches(2.5)
    add_rect(slide, cx, cy, bw, bh, fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
    add_rect(slide, cx, cy, bw, Inches(0.45), fill_rgb=accent)
    add_text_box(slide, f"📦 {tname}", cx + Inches(0.1), cy + Inches(0.04),
                 bw - Inches(0.2), Inches(0.38),
                 font_size=13, bold=True, color=WHITE)
    for j, col_name in enumerate(cols_list):
        yy = cy + Inches(0.55) + j * Inches(0.32)
        prefix = "🔑 " if "PK" in col_name else ("🔗 " if "FK" in col_name else "   ")
        add_text_box(slide, prefix + col_name, cx + Inches(0.1), yy,
                     bw - Inches(0.2), Inches(0.3),
                     font_size=10, color=BLUE_DARK)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 8 – Relasi Tabel (ERD sederhana)
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Relasi Tabel (ERD)", "Foreign Key dan kardinalitas antar tabel")
add_text_box(slide, "08 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

# Simplified ERD diagram
# Users (center-left)  →  workout_plans  →  workout_plans_exercises  ←  exercises
#                      →  workout_logs   →  workout_logs_exercises   ←

def erd_box(slide, name, x, y, color=BLUE_MID, w=Inches(2.3), h=Inches(0.6)):
    add_rect(slide, x, y, w, h, fill_rgb=color)
    add_text_box(slide, name, x, y, w, h, font_size=12, bold=True,
                 color=WHITE, align=PP_ALIGN.CENTER)
    return x + w/2, y + h/2  # center point

# Row positions
erd_box(slide, "users",                     Inches(0.3),  Inches(3.2), BLUE_DARK)
erd_box(slide, "workout_plans",             Inches(3.2),  Inches(2.0), BLUE_MID)
erd_box(slide, "workout_logs",              Inches(3.2),  Inches(4.5), BLUE_MID)
erd_box(slide, "workout_plans_exercises",   Inches(6.5),  Inches(2.0), ACCENT_GRN, w=Inches(3.0))
erd_box(slide, "workout_logs_exercises",    Inches(6.5),  Inches(4.5), ACCENT_GRN, w=Inches(3.0))
erd_box(slide, "exercises",                 Inches(10.3), Inches(3.2), ACCENT_CYAN, w=Inches(2.7))

# Arrow labels using text
arrows = [
    (Inches(2.6),  Inches(3.55), "1:N  CASCADE"),
    (Inches(2.6),  Inches(3.9),  ""),
    (Inches(5.5),  Inches(2.3),  "N:M  CASCADE"),
    (Inches(5.5),  Inches(4.8),  "N:M  CASCADE"),
    (Inches(9.8),  Inches(2.3),  "RESTRICT"),
    (Inches(9.8),  Inches(4.8),  "RESTRICT"),
]
for ax, ay, label in arrows:
    if label:
        add_text_box(slide, "→ " + label, ax, ay, Inches(2.3), Inches(0.35),
                     font_size=10, color=GRAY_TEXT, italic=True)

# Relasi list
rel_items = [
    "users  ──(1:N CASCADE)──▶  workout_plans   (satu user punya banyak rencana)",
    "users  ──(1:N CASCADE)──▶  workout_logs    (satu user punya banyak riwayat)",
    "workout_plans ──(N:M)──▶  exercises        via  workout_plans_exercises",
    "workout_logs  ──(N:M)──▶  exercises        via  workout_logs_exercises",
    "exercises     ──(RESTRICT)                  tidak bisa dihapus jika masih dipakai",
]
add_rect(slide, Inches(0.3), Inches(5.9), W - Inches(0.6), Inches(1.3),
         fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
for i, rel in enumerate(rel_items):
    add_text_box(slide, "•  " + rel,
                 Inches(0.5), Inches(5.95) + i * Inches(0.23),
                 W - Inches(1.0), Inches(0.22),
                 font_size=10, color=BLUE_DARK)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 9 – Alur Aplikasi
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Alur Aplikasi", "Navigation flow dari Login hingga Finish Workout")
add_text_box(slide, "09 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

# Flow chart
flow_nodes = [
    # (label, x, y, color)
    ("Login / Register",           Inches(0.4),  Inches(2.3), BLUE_DARK),
    ("Home (MainScaffold)",        Inches(2.85), Inches(2.3), BLUE_MID),
    ("Plan Editor",                Inches(5.3),  Inches(1.4), ACCENT_GRN),
    ("Workout Session",            Inches(5.3),  Inches(3.3), ACCENT_CYAN),
    ("History / Log Detail",       Inches(8.2),  Inches(2.3), RGBColor(0xA8, 0x55, 0xF7)),
    ("Profile",                    Inches(10.7), Inches(2.3), GRAY_TEXT),
]
node_w, node_h = Inches(2.2), Inches(0.65)
centers = {}
for label, nx, ny, color in flow_nodes:
    add_rect(slide, nx, ny, node_w, node_h, fill_rgb=color)
    add_text_box(slide, label, nx, ny, node_w, node_h, font_size=10, bold=True,
                 color=WHITE, align=PP_ALIGN.CENTER)
    centers[label] = (nx + node_w / 2, ny + node_h / 2)

# Arrows using text arrows
flow_arrows = [
    ("Login / Register",   Inches(2.62),  Inches(2.55),  "→ auth\nsuccess"),
    ("Home (MainScaffold)",Inches(5.08),  Inches(1.65),  "→ New Plan"),
    ("Home (MainScaffold)",Inches(5.08),  Inches(3.55),  "→ Start Workout"),
    ("Home (MainScaffold)",Inches(8.0),   Inches(2.55),  "→ History tab"),
    ("Home (MainScaffold)",Inches(10.5),  Inches(2.55),  "→ Profile tab"),
]
for _, ax, ay, label in flow_arrows:
    add_text_box(slide, label, ax, ay, Inches(0.9), Inches(0.55),
                 font_size=8, color=BLUE_MID, align=PP_ALIGN.CENTER, italic=True)

# Sub steps for Workout
add_rect(slide, Inches(5.2), Inches(4.2), Inches(2.4), Inches(2.7),
         fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
steps = ["1. Load PlanWithExercises", "2. Init completedSets = 0",
         "3. User taps +/− per exercise", "4. Progress bar update",
         "5. finishWorkout() → save log"]
for i, s in enumerate(steps):
    add_text_box(slide, f"  {s}", Inches(5.25), Inches(4.3) + i * Inches(0.48),
                 Inches(2.3), Inches(0.45), font_size=9, color=GRAY_TEXT)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 10 – Implementasi Room Database
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Implementasi Room Database", "GymDatabase.kt – Singleton pattern")
add_text_box(slide, "10 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

code1 = """@Database(
    entities = [
        UserEntity::class,
        ExerciseEntity::class,
        WorkoutPlanEntity::class,
        WorkoutPlanExerciseEntity::class,
        WorkoutLogEntity::class,
        WorkoutLogExerciseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GymDatabase : RoomDatabase() {
    abstract fun gymDao(): GymDao

    companion object {
        @Volatile private var INSTANCE: GymDatabase? = null

        fun get(context: Context): GymDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GymDatabase::class.java,
                    "gym_app.db"
                ).build().also { INSTANCE = it }
            }
    }
}"""
code_box(slide, code1, Inches(0.4), Inches(1.5), Inches(7.0), Inches(5.6))

# Side annotations
notes = [
    ("@Database", "Mendeklarasikan 6 Entity sebagai tabel SQLite"),
    ("version = 1", "Versi skema – increment saat migrasi"),
    ("@Volatile", "Thread-safe singleton untuk satu instance DB"),
    ("synchronized", "Double-checked locking mencegah race condition"),
    ("gym_app.db", "Nama file SQLite yang disimpan di internal storage"),
]
for i, (keyword, desc) in enumerate(notes):
    y = Inches(1.55) + i * Inches(1.0)
    add_rect(slide, Inches(7.6), y, Inches(1.4), Inches(0.35), fill_rgb=BLUE_LIGHT)
    add_text_box(slide, keyword, Inches(7.6), y, Inches(1.4), Inches(0.35),
                 font_size=10, bold=True, color=BLUE_MID, align=PP_ALIGN.CENTER)
    add_text_box(slide, desc, Inches(7.6), y + Inches(0.38), Inches(5.3), Inches(0.55),
                 font_size=10, color=GRAY_TEXT, wrap=True)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 11 – Implementasi Repository Pattern
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Implementasi Repository Pattern", "GymRepository.kt – Single source of truth")
add_text_box(slide, "11 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

code2 = """class GymRepository(
    private val context: Context,
    private val dao: GymDao
) {
    private val prefs = context
        .getSharedPreferences("auth", MODE_PRIVATE)

    // ── Auth ──────────────────────────────────
    suspend fun register(...): Result<UserEntity> {
        if (dao.findDuplicateUser(email, username) != null)
            return Result.failure(...)
        dao.insertUser(user)
        setActiveUser(user.id)
        return Result.success(user)
    }

    suspend fun login(identity, password): Result<UserEntity> {
        val user = dao.login(identity, password.sha256())
            ?: return Result.failure(...)
        return Result.success(user)
    }

    // ── Plans ─────────────────────────────────
    fun observePlans(): Flow<List<WorkoutPlanEntity>>

    suspend fun savePlan(...): Result<String>

    // ── Workout Logging ───────────────────────
    suspend fun finishWorkout(...): Result<String>

    // ── Stats ─────────────────────────────────
    fun observeVolumeStats(): Flow<List<VolumeStat>>

    // ── Password hashing ──────────────────────
    private fun String.sha256(): String { ... }
}"""
code_box(slide, code2, Inches(0.4), Inches(1.5), Inches(7.0), Inches(5.6))

points = [
    "Menjadi satu-satunya jalur akses data (Single Source of Truth)",
    "Menyembunyikan kompleksitas DAO dari ViewModel",
    "Password di-hash menggunakan SHA-256 (MessageDigest)",
    "Session user disimpan di SharedPreferences",
    "Menggunakan Kotlin Result<T> untuk error handling yang bersih",
    "Flow<T> untuk reactive data stream ke UI",
]
add_rect(slide, Inches(7.6), Inches(1.5), Inches(5.3), Inches(5.6),
         fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
add_text_box(slide, "Poin Penting", Inches(7.7), Inches(1.6), Inches(5.0), Inches(0.4),
             font_size=14, bold=True, color=BLUE_DARK)
for i, p in enumerate(points):
    add_text_box(slide, f"●  {p}", Inches(7.7), Inches(2.1) + i * Inches(0.78),
                 Inches(5.0), Inches(0.7), font_size=11, color=GRAY_TEXT, wrap=True)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 12 – Implementasi ViewModel
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Implementasi ViewModel", "GymViewModel.kt – State & business logic")
add_text_box(slide, "12 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

code3 = """class GymViewModel(
    private val repository: GymRepository
) : ViewModel() {

    // ── Reactive State ────────────────────────
    val activeUser: StateFlow<UserEntity?>
    val plans:  StateFlow<List<WorkoutPlanEntity>>
    val logs:   StateFlow<List<WorkoutLogEntity>>
    val stats:  StateFlow<List<VolumeStat>>

    // ── Editor & Session UI State ─────────────
    val editorState  = MutableStateFlow(PlanEditorState())
    val sessionState = MutableStateFlow(WorkoutSessionState())

    // ── Session Logic ─────────────────────────
    fun completeSet(exerciseId: String, delta: Int) {
        val next = (completedSets[id] + delta)
            .coerceIn(0, exercise.sets)
        sessionState.value = state.copy(
            completedSets = completedSets + (id to next)
        )
    }

    fun finishWorkout(requireAll, onSuccess) {
        viewModelScope.launch {
            repository.finishWorkout(plan,
                completedSets, duration)
                .onSuccess { onSuccess() }
        }
    }
}"""
code_box(slide, code3, Inches(0.4), Inches(1.5), Inches(7.0), Inches(5.6))

# State diagram
states = [
    ("PlanEditorState",      "planId\nname\nrows: List<EditableExercise>\nmessage",      Inches(7.7), Inches(1.6)),
    ("WorkoutSessionState",  "plan: WorkoutPlanWithExercises\nstartedAt\ncompletedSets\nallComplete: Boolean",
     Inches(7.7), Inches(3.6)),
]
for sname, sfields, sx, sy in states:
    add_rect(slide, sx, sy, Inches(5.2), Inches(1.75),
             fill_rgb=WHITE, line_rgb=BLUE_MID, line_pt=1.5)
    add_rect(slide, sx, sy, Inches(5.2), Inches(0.45), fill_rgb=BLUE_MID)
    add_text_box(slide, sname, sx, sy, Inches(5.2), Inches(0.45),
                 font_size=12, bold=True, color=WHITE, align=PP_ALIGN.CENTER)
    add_text_box(slide, sfields, sx + Inches(0.1), sy + Inches(0.5),
                 Inches(5.0), Inches(1.2), font_size=10, color=GRAY_TEXT, wrap=True)

add_rect(slide, Inches(7.7), Inches(5.55), Inches(5.2), Inches(1.4),
         fill_rgb=BLUE_PALE, line_rgb=BLUE_LIGHT, line_pt=1)
add_text_box(slide, "flatMapLatest + stateIn",
             Inches(7.8), Inches(5.6), Inches(5.0), Inches(0.4),
             font_size=12, bold=True, color=BLUE_DARK)
add_text_box(slide,
    "reloadKey.flatMapLatest { repository.observePlans() }\n"
    ".stateIn(viewModelScope, WhileSubscribed(5_000), emptyList())",
    Inches(7.8), Inches(6.05), Inches(5.0), Inches(0.8),
    font_size=9, color=GRAY_TEXT, wrap=True)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 13 – Implementasi UI Jetpack Compose
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Implementasi UI – Jetpack Compose", "Screens.kt – Composable functions")
add_text_box(slide, "13 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

screens = [
    ("LoginScreen",       "Autentikasi user dengan OutlinedTextField + PasswordVisualTransformation"),
    ("RegisterScreen",    "Form registrasi 4 field + validasi password match lokal"),
    ("MainScaffold",      "3-tab bottom nav: Home • History • Profile"),
    ("HomeTabContent",    "LazyColumn: daftar workout plan cards + statistics volume"),
    ("HistoryTabContent", "Riwayat sesi latihan + detail per exercise dalam tabel"),
    ("ProfileTabContent", "Edit profil user + tombol logout"),
    ("PlanEditorScreen",  "CRUD latihan dengan ExerciseEditorDialog + gambar preview"),
    ("WorkoutScreen",     "Live session: progress bar, hero image, +/- set counter"),
]
for i, (name, desc) in enumerate(screens):
    col = i % 2
    row = i // 2
    cx = Inches(0.4) + col * Inches(6.4)
    cy = Inches(1.6) + row * Inches(1.35)
    add_rect(slide, cx, cy, Inches(6.1), Inches(1.2),
             fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
    add_rect(slide, cx, cy, Inches(6.1), Inches(0.06), fill_rgb=BLUE_MID)
    add_text_box(slide, f"@Composable  {name}",
                 cx + Inches(0.1), cy + Inches(0.1), Inches(5.8), Inches(0.4),
                 font_size=12, bold=True, color=BLUE_DARK)
    add_text_box(slide, desc, cx + Inches(0.1), cy + Inches(0.55), Inches(5.8), Inches(0.6),
                 font_size=10, color=GRAY_TEXT, wrap=True)

# Bottom tip
add_rect(slide, Inches(0.4), H - Inches(0.9), W - Inches(0.8), Inches(0.55),
         fill_rgb=BLUE_LIGHT)
add_text_box(slide,
    "💡  State hoisting via collectAsState() — ViewModel menjadi single source of truth, UI hanya observe dan render",
    Inches(0.55), H - Inches(0.88), W - Inches(1.1), Inches(0.5),
    font_size=11, color=BLUE_DARK)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 14 – Fitur Workout Plan
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Fitur Workout Plan", "Membuat & mengelola rencana latihan")
add_text_box(slide, "14 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

# Left: feature list
features_plan = [
    ("➕ Buat Plan Baru",    "Nama workout + tambah exercise dari catalog 6 kategori (Squat, Hinge, Lunge, Push, Pull, Rotation)"),
    ("✏️ Edit Plan",         "Ubah nama, tambah/hapus/edit exercise via ExerciseEditorDialog dengan preview gambar real-time"),
    ("🗑️ Hapus Plan",        "Delete plan beserta semua exercise-nya (CASCADE) dengan konfirmasi dialog"),
    ("📋 Validasi Input",    "Sets & reps wajib positif, setiap exercise hanya boleh muncul sekali per plan"),
    ("🏃 Mulai Latihan",     "Tap card plan → WorkoutScreen dengan semua exercise ter-load otomatis"),
]
for i, (title, desc) in enumerate(features_plan):
    y = Inches(1.65) + i * Inches(1.05)
    add_rect(slide, Inches(0.4), y, Inches(7.5), Inches(0.9),
             fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
    add_rect(slide, Inches(0.4), y, Inches(0.07), Inches(0.9), fill_rgb=BLUE_MID)
    add_text_box(slide, title, Inches(0.55), y + Inches(0.05), Inches(7.0), Inches(0.35),
                 font_size=13, bold=True, color=BLUE_DARK)
    add_text_box(slide, desc, Inches(0.55), y + Inches(0.45), Inches(7.0), Inches(0.42),
                 font_size=10, color=GRAY_TEXT, wrap=True)

# Right: exercise catalog breakdown
add_rect(slide, Inches(8.2), Inches(1.6), Inches(4.7), Inches(5.3),
         fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
add_rect(slide, Inches(8.2), Inches(1.6), Inches(4.7), Inches(0.45), fill_rgb=BLUE_DARK)
add_text_box(slide, "Exercise Catalog  (29 gerakan)", Inches(8.25), Inches(1.62),
             Inches(4.5), Inches(0.42), font_size=12, bold=True, color=WHITE)

catalog = [
    ("Squat",    "Bodyweight, Goblet, Back, Front, Box Squat"),
    ("Hinge",    "Deadlift, Romanian DL, KB Swing, Good Morning, Hip Thrust"),
    ("Lunge",    "Walking, Reverse, Bulgarian Split, Lateral Lunge"),
    ("Push",     "Push-Up, Bench Press, OHP, DB Shoulder Press, Incline BP"),
    ("Pull",     "Pull-Up, Bent-Over Row, Lat Pulldown, Inverted Row"),
    ("Rotation", "Russian Twist, Cable Woodchopper, Med Ball Throw, Bicycle Crunch, Landmine"),
]
cat_colors = [BLUE_MID, ACCENT_CYAN, ACCENT_GRN, RGBColor(0xF5,0x9E,0x0B),
              RGBColor(0xEC,0x48,0x99), RGBColor(0xA8,0x55,0xF7)]
for i, ((cat, exs), color) in enumerate(zip(catalog, cat_colors)):
    y = Inches(2.15) + i * Inches(0.77)
    add_rect(slide, Inches(8.3), y, Inches(0.75), Inches(0.55), fill_rgb=color)
    add_text_box(slide, cat, Inches(8.3), y, Inches(0.75), Inches(0.55),
                 font_size=10, bold=True, color=WHITE, align=PP_ALIGN.CENTER)
    add_text_box(slide, exs, Inches(9.1), y + Inches(0.05), Inches(3.7), Inches(0.5),
                 font_size=9, color=GRAY_TEXT, wrap=True)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 15 – Fitur Exercise
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Fitur Exercise", "Katalog gerakan & manajemen exercise dalam plan")
add_text_box(slide, "15 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

# ExerciseOption model
code4 = """data class EditableExercise(
    val type: String = "Squat",
    val exerciseName: String = "Bodyweight Squat",
    val sets: String = "3",
    val reps: String = "10",
    val weight: Int = 5    // kg: 5,10,25,50,100
)

// Catalog pre-seeded on first launch
object ExerciseCatalog {
    val byType: Map<String, List<String>>
    val weights = listOf(5, 10, 25, 50, 100)

    fun seedEntities(): List<ExerciseEntity>
    fun exercisesFor(type): List<ExerciseOption>
    fun option(type, name): ExerciseOption
}

// ExerciseEditorDialog
OptionMenu("Type", current.type,
    byType.keys.toList()) { newType ->
    current = current.copy(
        type = newType,
        exerciseName = exercisesFor(newType).first().name
    )
}"""
code_box(slide, code4, Inches(0.4), Inches(1.5), Inches(5.8), Inches(5.6))

# Feature breakdown right
exfeatures = [
    ("🖼️ Gambar Preview",    "Setiap exercise memiliki drawable resource unik\n(29 gambar) yang ditampilkan di card & dialog"),
    ("🔄 Auto-reset Name",   "Saat tipe exercise berubah, nama otomatis\ndi-reset ke exercise pertama kategori tersebut"),
    ("⚖️ Pilihan Beban",     "Dropdown berat badan: 5 / 10 / 25 / 50 / 100 kg,\ndisimpan sebagai Integer di database"),
    ("🔑 Seed on Start",     "ExerciseCatalog.seedEntities() dipanggil\ndi init ViewModel – IGNORE jika sudah ada"),
    ("🔒 Uniqueness Check",  "Setiap exercise hanya boleh muncul sekali\nper workout plan (distinctBy exercisesId)"),
]
for i, (title, desc) in enumerate(exfeatures):
    y = Inches(1.6) + i * Inches(1.1)
    add_rect(slide, Inches(6.5), y, Inches(6.4), Inches(0.95),
             fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
    add_rect(slide, Inches(6.5), y, Inches(0.07), Inches(0.95), fill_rgb=ACCENT_CYAN)
    add_text_box(slide, title, Inches(6.65), y + Inches(0.05), Inches(6.0), Inches(0.38),
                 font_size=13, bold=True, color=BLUE_DARK)
    add_text_box(slide, desc, Inches(6.65), y + Inches(0.48), Inches(6.0), Inches(0.45),
                 font_size=10, color=GRAY_TEXT, wrap=True)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 16 – Fitur Progress Tracking
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Fitur Progress Tracking", "Statistik volume & riwayat workout")
add_text_box(slide, "16 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

# SQL query highlight
sql_code = """-- Volume Statistics Query (GymDao.kt)
SELECT
    strftime('%Y-W%W',
        datetime(wl.complete_at / 1000, 'unixepoch')
    )                              AS week,
    wl.name                        AS workout,
    e.name                         AS exercise,
    SUM(wle.sets_completed
        * wle.reps
        * wle.weights)             AS volume
FROM workout_logs wl
INNER JOIN workout_logs_exercises wle
    ON wle.workout_logs_id = wl.id
INNER JOIN exercises e
    ON e.id = wle.exercises_id
WHERE wl.users_id = :userId
GROUP BY week, workout, exercise
ORDER BY week DESC, workout, exercise"""
code_box(slide, sql_code, Inches(0.4), Inches(1.5), Inches(7.0), Inches(5.3),
         bg=RGBColor(0x0F, 0x17, 0x29))

# Right: tracking features
tracking = [
    ("📊 Volume Formula",   "Volume = sets_completed × reps × weights (kg)\nMetrik standar untuk mengukur intensitas latihan"),
    ("📅 Group per Minggu", "strftime('%Y-W%W') mengelompokkan data\nper minggu ISO – tampilan progress mingguan"),
    ("🔄 Reactive Stream",  "observeVolumeStats() mengembalikan Flow<List<VolumeStat>>\n– UI auto-update saat data baru masuk"),
    ("⏱️ Durasi Latihan",   "durationMillis = completeAt - startedAt,\nditampilkan sebagai 'X min' di History tab"),
    ("✅ Completed Sets",   "Hanya exercise dengan setsCompleted > 0\nyang disimpan ke workout_logs_exercises"),
]
for i, (title, desc) in enumerate(tracking):
    y = Inches(1.6) + i * Inches(1.1)
    add_rect(slide, Inches(7.6), y, Inches(5.3), Inches(0.95),
             fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
    add_rect(slide, Inches(7.6), y, Inches(0.07), Inches(0.95), fill_rgb=ACCENT_GRN)
    add_text_box(slide, title, Inches(7.75), y + Inches(0.05), Inches(4.9), Inches(0.38),
                 font_size=13, bold=True, color=BLUE_DARK)
    add_text_box(slide, desc, Inches(7.75), y + Inches(0.48), Inches(4.9), Inches(0.45),
                 font_size=10, color=GRAY_TEXT, wrap=True)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 17 – Screenshot Halaman Utama (mockup)
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Tampilan Halaman Utama", "Home • History • Profile")
add_text_box(slide, "17 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

def phone_mockup(slide, x, y, title_screen, elements, w=Inches(3.5), h=Inches(5.0)):
    """Draw a phone-shaped mockup."""
    # Phone body
    add_rect(slide, x, y, w, h, fill_rgb=RGBColor(0x1C, 0x1C, 0x1C),
             line_rgb=BLUE_DARK, line_pt=2)
    # Screen area
    screen_pad = Inches(0.12)
    add_rect(slide, x + screen_pad, y + Inches(0.35),
             w - 2*screen_pad, h - Inches(0.7),
             fill_rgb=RGBColor(0xFA, 0xFA, 0xFA))
    # Notch
    add_rect(slide, x + w/2 - Inches(0.4), y + Inches(0.1),
             Inches(0.8), Inches(0.15), fill_rgb=RGBColor(0x1C,0x1C,0x1C))
    # Screen title bar
    add_rect(slide, x + screen_pad, y + Inches(0.35),
             w - 2*screen_pad, Inches(0.45),
             fill_rgb=RGBColor(0x1C,0x1C,0x1C))
    add_text_box(slide, title_screen,
                 x + screen_pad, y + Inches(0.38),
                 w - 2*screen_pad, Inches(0.4),
                 font_size=9, bold=True, color=WHITE, align=PP_ALIGN.CENTER)
    # Content
    for i, (label, color) in enumerate(elements):
        ey = y + Inches(0.9) + i * Inches(0.62)
        add_rect(slide, x + screen_pad + Inches(0.05), ey,
                 w - 2*screen_pad - Inches(0.1), Inches(0.5),
                 fill_rgb=color)
        add_text_box(slide, label, x + screen_pad + Inches(0.1), ey,
                     w - 2*screen_pad - Inches(0.2), Inches(0.5),
                     font_size=8, color=RGBColor(0x1C,0x1C,0x1C))
    # Bottom nav
    add_rect(slide, x + screen_pad, y + h - Inches(0.7),
             w - 2*screen_pad, Inches(0.35),
             fill_rgb=WHITE, line_rgb=BLUE_LIGHT, line_pt=1)
    for ni, nav in enumerate(["🏠", "🔄", "👤"]):
        nx = x + screen_pad + Inches(0.3) + ni * Inches(1.0)
        add_text_box(slide, nav, nx, y + h - Inches(0.67),
                     Inches(0.5), Inches(0.3), font_size=12, align=PP_ALIGN.CENTER)

# Home screen
phone_mockup(slide, Inches(0.5), Inches(1.45), "Home",
    [("Hello, Athlete 🏋️  Ready to train?", RGBColor(0xFA, 0xFA, 0xFA)),
     ("+ New Plan        Workout Plans",      RGBColor(0xBE, 0xF2, 0x64)),
     ("Push Day          modified: today",    RGBColor(0xBE, 0xF2, 0x64)),
     ("Pull & Core       modified: 2d ago",   RGBColor(0xBE, 0xF2, 0x64)),
     ("─────── Statistics ──────",            RGBColor(0xF8, 0xFA, 0xFC)),
     ("Deadlift  2025-W24  105 kg vol",       RGBColor(0xF8, 0xFA, 0xFC)),
     ("Push-Up   2025-W24   60 kg vol",       RGBColor(0xF8, 0xFA, 0xFC))], w=Inches(3.7))

# History screen
phone_mockup(slide, Inches(4.7), Inches(1.45), "History – 3 sessions",
    [("Push Day   📅 17 Jun  ⏱ 42 min",    RGBColor(0xBE, 0xF2, 0x64)),
     ("Pull Core  📅 15 Jun  ⏱ 38 min",    RGBColor(0xBE, 0xF2, 0x64)),
     ("Leg Day    📅 13 Jun  ⏱ 55 min",    RGBColor(0xBE, 0xF2, 0x64)),
     ("──── Detail (tap) ────",              RGBColor(0xF8, 0xFA, 0xFC)),
     ("Type | Name   | Wt | Reps | Sets",   RGBColor(0xF8, 0xFA, 0xFC)),
     ("Push | Bench  | 50 |  10  |  4✓",   RGBColor(0xBE, 0xF2, 0x64)),
     ("Pull | Row    | 25 |  12  |  3✓",   RGBColor(0xBE, 0xF2, 0x64))], w=Inches(3.7))

# Profile screen
phone_mockup(slide, Inches(8.9), Inches(1.45), "Profile",
    [("      👤 Athlete Avatar",             RGBColor(0xBE, 0xF2, 0x64)),
     ("Username: john_doe",                  RGBColor(0xF8, 0xFA, 0xFC)),
     ("Email: john@example.com",             RGBColor(0xF8, 0xFA, 0xFC)),
     ("Date of Birth:  1999-05-20",          RGBColor(0xF8, 0xFA, 0xFC)),
     ("User ID: a3f7c2b1",                   RGBColor(0xF8, 0xFA, 0xFC)),
     ("   [ Save Changes ]",                 RGBColor(0xBE, 0xF2, 0x64)),
     ("   [ Log Out ]   ← red border",       RGBColor(0xFE, 0xE2, 0xE2))], w=Inches(3.7))


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 18 – Screenshot Halaman Workout
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Tampilan Halaman Workout", "Plan Editor & Live Workout Session")
add_text_box(slide, "18 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

# Plan Editor mockup
phone_mockup(slide, Inches(0.5), Inches(1.45), "New Workout Plan",
    [("Workout Title: [ Push Day       ]", RGBColor(0xF8, 0xFA, 0xFC)),
     ("  [+ Add Exercise ]",               RGBColor(0xBE, 0xF2, 0x64)),
     ("🖼 Bench Press  50kg 4×10  ✏️🗑️",  RGBColor(0xF8, 0xFA, 0xFC)),
     ("🖼 OHP          25kg 3×12  ✏️🗑️",  RGBColor(0xF8, 0xFA, 0xFC)),
     ("🖼 Push-Up       5kg 3×20  ✏️🗑️",  RGBColor(0xF8, 0xFA, 0xFC)),
     ("        ExerciseEditorDialog",       RGBColor(0xDB, 0xEA, 0xFE)),
     ("[ Type ▼] [Exercise ▼] Sets Reps",  RGBColor(0xDB, 0xEA, 0xFE))], w=Inches(3.7))

# Workout Session mockup
phone_mockup(slide, Inches(4.7), Inches(1.45), "Push Day – Live Session",
    [("   🖼️  [Hero Image – Bench Press]",  RGBColor(0xF8, 0xFA, 0xFC)),
     ("Progress ████░░  2 / 3 exercises",   RGBColor(0xEC, 0xFC, 0xCB)),
     ("Type | Name    | Wt | Rep | Sets",   RGBColor(0xF8, 0xFA, 0xFC)),
     ("Push | Bench   | 50 | 10  | 4/4 ✓", RGBColor(0xBE, 0xF2, 0x64)),
     ("Push | OHP     | 25 | 12  | 2/3 →", RGBColor(0xEC, 0xFC, 0xCB)),
     ("Push | Push-Up |  5 | 20  | 0/3",   RGBColor(0xFF, 0xFF, 0xFF)),
     ("     [ Finish Workout ]",            RGBColor(0xBE, 0xF2, 0x64))], w=Inches(3.7))

# Login/Register mockup
phone_mockup(slide, Inches(8.9), Inches(1.45), "Register / Login",
    [("     🏋️  GymApp Icon",              RGBColor(0xBE, 0xF2, 0x64)),
     ("Welcome Back / Create Account",      RGBColor(0xFA, 0xFA, 0xFA)),
     ("[ Username or Email           ]",    RGBColor(0xF3, 0xF4, 0xF6)),
     ("[ Password             👁️     ]",    RGBColor(0xF3, 0xF4, 0xF6)),
     ("     ● ● Error message here",        RGBColor(0xFE, 0xE2, 0xE2)),
     ("   ───────────────────────────",     RGBColor(0xFA, 0xFA, 0xFA)),
     ("   [ Log In ]  [ Create Account ]",  RGBColor(0x1C, 0x1C, 0x1C))], w=Inches(3.7))


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 19 – Tantangan dan Solusi
# ══════════════════════════════════════════════════════════════════════════════
slide = make_slide(prs, "Tantangan & Solusi", "Hambatan teknis dan cara mengatasinya")
add_text_box(slide, "19 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

challenges = [
    ("⚠️ Thread Safety DB",
     "Race condition pada singleton GymDatabase",
     "✅ Double-checked locking dengan @Volatile + synchronized{}"),
    ("⚠️ Reactive State Sync",
     "UI tidak update otomatis saat data DB berubah",
     "✅ Kotlin Flow + flatMapLatest + reloadKey trigger"),
    ("⚠️ Navigation & Session",
     "WorkoutScreen harus tidak reset saat rekomposisi",
     "✅ LaunchedEffect(planId) – hanya dipanggil saat planId berubah"),
    ("⚠️ Foreign Key Constraints",
     "Hapus exercise gagal jika masih dipakai di plan/log",
     "✅ RESTRICT pada exercises, CASCADE pada plans & logs"),
    ("⚠️ Password Security",
     "Password tidak boleh disimpan dalam plaintext",
     "✅ SHA-256 via MessageDigest sebelum disimpan ke DB"),
]
for i, (challenge, problem, solution) in enumerate(challenges):
    y = Inches(1.6) + i * Inches(1.08)
    # Challenge label
    add_rect(slide, Inches(0.4), y, Inches(1.8), Inches(0.9),
             fill_rgb=RGBColor(0xFE, 0xF0, 0xC8))
    add_text_box(slide, challenge, Inches(0.4), y + Inches(0.1),
                 Inches(1.8), Inches(0.7), font_size=11, bold=True,
                 color=RGBColor(0x92, 0x40, 0x0E), align=PP_ALIGN.CENTER)
    # Problem
    add_rect(slide, Inches(2.3), y, Inches(4.5), Inches(0.9),
             fill_rgb=RGBColor(0xFE, 0xE2, 0xE2), line_rgb=RGBColor(0xFC, 0xA5, 0xA5), line_pt=1)
    add_text_box(slide, problem, Inches(2.4), y + Inches(0.15), Inches(4.3), Inches(0.65),
                 font_size=11, color=RGBColor(0x7F, 0x1D, 0x1D), wrap=True)
    # Arrow
    add_text_box(slide, "→", Inches(6.9), y + Inches(0.25),
                 Inches(0.4), Inches(0.4), font_size=20, color=BLUE_MID, align=PP_ALIGN.CENTER)
    # Solution
    add_rect(slide, Inches(7.4), y, Inches(5.5), Inches(0.9),
             fill_rgb=RGBColor(0xDC, 0xFC, 0xE7), line_rgb=RGBColor(0x86, 0xEF, 0xAC), line_pt=1)
    add_text_box(slide, solution, Inches(7.5), y + Inches(0.15), Inches(5.3), Inches(0.65),
                 font_size=11, color=RGBColor(0x14, 0x53, 0x2D), wrap=True)


# ══════════════════════════════════════════════════════════════════════════════
# SLIDE 20 – Kesimpulan
# ══════════════════════════════════════════════════════════════════════════════
slide = prs.slides.add_slide(BLANK)
add_rect(slide, 0, 0, W, H, fill_rgb=BLUE_DARK)
add_rect(slide, 0, 0, Inches(0.5), H, fill_rgb=BLUE_MID)
add_rect(slide, Inches(0.5), 0, Inches(0.12), H, fill_rgb=ACCENT_CYAN)
add_text_box(slide, "20 / 20", W - Inches(1.2), H - Inches(0.4), Inches(1.0), Inches(0.3),
             font_size=10, color=GRAY_TEXT, align=PP_ALIGN.RIGHT)

add_text_box(slide, "Kesimpulan", Inches(0.8), Inches(0.4), Inches(11), Inches(0.7),
             font_size=34, bold=True, color=WHITE)
add_rect(slide, Inches(0.8), Inches(1.15), Inches(5), Inches(0.05), fill_rgb=ACCENT_CYAN)

conclusions = [
    ("🏗️", "Arsitektur",     "MVVM dengan Room + Repository Pattern menghasilkan kode yang terstruktur,\nterpisah antara UI, logika, dan data."),
    ("🔄", "Reaktivitas",    "Kotlin Flow + StateFlow memastikan UI selalu sinkron dengan\ndata database secara real-time tanpa polling."),
    ("🛡️", "Keamanan Data",  "SHA-256 untuk password, foreign key untuk integritas data,\ndan Singleton pattern untuk thread-safety database."),
    ("📊", "Analitik",       "Query SQL agregasi menghasilkan statistik volume latihan\nmingguan yang informatif untuk monitoring progress."),
    ("🚀", "Pengembangan",   "Dapat dikembangkan dengan fitur sinkronisasi cloud, notifikasi jadwal,\ngrafik progress, dan rencana latihan berbasis AI."),
]
for i, (icon, title, desc) in enumerate(conclusions):
    y = Inches(1.4) + i * Inches(1.15)
    add_rect(slide, Inches(0.8), y, W - Inches(1.6), Inches(0.95),
             fill_rgb=RGBColor(0x0A, 0x1E, 0x3F))
    add_rect(slide, Inches(0.8), y, Inches(0.07), Inches(0.95), fill_rgb=ACCENT_CYAN)
    add_text_box(slide, icon, Inches(0.95), y + Inches(0.12),
                 Inches(0.5), Inches(0.5), font_size=20)
    add_text_box(slide, title, Inches(1.55), y + Inches(0.08),
                 Inches(2.0), Inches(0.38), font_size=13, bold=True, color=ACCENT_CYAN)
    add_text_box(slide, desc, Inches(3.65), y + Inches(0.08),
                 W - Inches(4.5), Inches(0.8), font_size=11, color=RGBColor(0xCB, 0xD5, 0xE1),
                 wrap=True)

add_text_box(slide,
    "GymApp  •  Pemrograman Perangkat Bergerak B  •  Final Project 2024/2025",
    Inches(0.8), H - Inches(0.55), W - Inches(1.6), Inches(0.4),
    font_size=11, color=RGBColor(0x64, 0x74, 0x8B), align=PP_ALIGN.CENTER)


# ══════════════════════════════════════════════════════════════════════════════
# Save
# ══════════════════════════════════════════════════════════════════════════════
out_path = r"C:\Users\Mathias\Documents\GitHub\fp_ppb_b_v_xedoc\GymApp_Presentation.pptx"
prs.save(out_path)
print(f"✅  Saved: {out_path}")
print(f"    Slides: {len(prs.slides)}")
