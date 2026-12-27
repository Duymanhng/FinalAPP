"""Render EduTier 20s motion-graphics promo videos (16:9 and 9:16) with Pillow + NumPy + imageio-ffmpeg."""
import math
import os
import subprocess
import time
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter
import imageio_ffmpeg

BASE = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(BASE, "assets")
FONT_DIR = r"C:\Windows\Fonts"

DURATION = 20.0
FPS = 30
TOTAL_FRAMES = int(DURATION * FPS)

APP_NAME = "EduTier"
TEAM_NAME = "Nhóm 3"
SLOGAN = "Học liệu vì tương lai"


def font(name, size):
    path = os.path.join(FONT_DIR, name)
    return ImageFont.truetype(path, size)


F_BOLD = "segoeuib.ttf"
F_REG = "segoeui.ttf"


def clamp(v, a=0.0, b=1.0):
    return max(a, min(b, v))


def prog(t, a, b):
    return clamp((t - a) / (b - a))


def ease_out_cubic(x):
    x = clamp(x)
    return 1.0 - (1.0 - x) ** 3


def ease_out_back(x):
    x = clamp(x)
    c1 = 1.70158
    c3 = c1 + 1.0
    return 1.0 + c3 * ((x - 1.0) ** 3) + c1 * ((x - 1.0) ** 2)


def make_gradient_bg(W, H, c1, c2, glow_xy=None, glow_color=None, glow_radius=0.5, grid_color=None, grid_step=52):
    y = np.linspace(0, 1, H, dtype=np.float32)[:, None]
    x = np.linspace(0, 1, W, dtype=np.float32)[None, :]
    t = 0.55 * x + 0.45 * y
    arr = np.zeros((H, W, 3), dtype=np.float32)
    for ch in range(3):
        arr[:, :, ch] = c1[ch] * (1.0 - t) + c2[ch] * t

    if glow_xy and glow_color:
        gx, gy = glow_xy
        dist = np.sqrt(((x - gx) * W) ** 2 + ((y - gy) * H) ** 2)
        rad = max(W, H) * glow_radius
        a = np.clip(1.0 - dist / rad, 0.0, 1.0) ** 2.0 * (glow_color[3] / 255.0)
        for ch in range(3):
            arr[:, :, ch] = arr[:, :, ch] * (1.0 - a) + glow_color[ch] * a

    img = Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), mode="RGB").convert("RGBA")
    if grid_color:
        ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(ov)
        for px in range(0, W, grid_step):
            d.line([(px, 0), (px, H)], fill=grid_color, width=1)
        for py in range(0, H, grid_step):
            d.line([(0, py), (W, py)], fill=grid_color, width=1)
        img = Image.alpha_composite(img, ov)
    return img


def load_asset(name, max_size=None):
    p = os.path.join(ASSETS, name)
    if not os.path.exists(p):
        return None
    im = Image.open(p).convert("RGBA")
    if max_size:
        im.thumbnail((max_size, max_size), Image.Resampling.LANCZOS)
    return im


def load_logo_dark_clean(target_w):
    im = Image.open(os.path.join(ASSETS, "logo_edutier_white_clean.png")).convert("RGBA")
    ratio = target_w / im.width
    return im.resize((int(target_w), int(im.height * ratio)), Image.Resampling.LANCZOS)


def draw_pill(draw, x, y, text, fnt, bg, fg, border=None, pad_x=20, pad_y=9):
    bbox = draw.textbbox((0, 0), text, font=fnt)
    tw, th = bbox[2] - bbox[0], bbox[3] - bbox[1]
    w = tw + pad_x * 2
    h = th + pad_y * 2
    draw.rounded_rectangle([x, y, x + w, y + h], radius=h // 2, fill=bg, outline=border, width=2 if border else 0)
    draw.text((x + pad_x, y + pad_y - bbox[1]), text, font=fnt, fill=fg)
    return w, h


def paste_centered(base, im, cx, cy):
    base.alpha_composite(im, (int(cx - im.width / 2), int(cy - im.height / 2)))


def build_renderer(W, H, portrait=False):
    # Precompute crisp backgrounds
    bg1 = make_gradient_bg(W, H, (4, 9, 20), (13, 27, 59), (0.5, 0.48), (21, 101, 216, 118), 0.54, (255, 255, 255, 10), 48)
    bg2 = make_gradient_bg(W, H, (10, 33, 89), (21, 101, 216), (0.78, 0.36), (96, 165, 250, 105), 0.52, (255, 255, 255, 14), 52)
    bg3 = make_gradient_bg(W, H, (244, 247, 252), (236, 245, 242), (0.72, 0.5), (16, 185, 129, 48), 0.48, (15, 23, 42, 12), 48)
    bg4 = make_gradient_bg(W, H, (10, 14, 24), (26, 19, 11), (0.7, 0.45), (217, 119, 6, 86), 0.50, (255, 255, 255, 10), 52)
    bg5 = make_gradient_bg(W, H, (6, 20, 25), (10, 26, 46), (0.28, 0.5), (15, 118, 110, 110), 0.46, (45, 212, 191, 16), 46)
    bg5 = Image.alpha_composite(
        bg5,
        make_gradient_bg(W, H, (0, 0, 0), (0, 0, 0), (0.78, 0.5), (37, 99, 235, 90), 0.44)
        .convert("RGBA")
        .point(lambda p: p)
    )
    # Fix bg5 properly (just add second glow directly)
    bg5 = make_gradient_bg(W, H, (6, 20, 25), (12, 24, 48), (0.3, 0.5), (15, 118, 110, 115), 0.46, (45, 212, 191, 16), 46)
    bg6_light = make_gradient_bg(W, H, (248, 250, 252), (235, 242, 255), (0.5, 0.48), (37, 99, 235, 50), 0.55)
    bg6_dark = make_gradient_bg(W, H, (5, 8, 17), (10, 18, 38), (0.5, 0.5), (21, 101, 216, 95), 0.50)

    # Load assets
    logo_light_sm = load_asset("logo1.webp", 112 if portrait else 102)
    logo_light_lg = load_asset("logo1.webp", 220 if portrait else 210)
    logo_dark = load_logo_dark_clean(int(W * 0.78) if portrait else 600)
    icons = [
        load_asset("computer.png", 44),
        load_asset("math.png", 44),
        load_asset("language.png", 44),
        load_asset("money.png", 44),
    ]

    # Fonts
    f_pill = font(F_BOLD, 16 if portrait else 15)
    f_h1_xl = font(F_BOLD, 88 if portrait else 96)
    f_h1 = font(F_BOLD, 68 if portrait else 74)
    f_h2 = font(F_BOLD, 38 if portrait else 48)
    f_sub = font(F_REG, 22 if portrait else 22)
    f_card_t = font(F_BOLD, 24 if portrait else 22)
    f_card_s = font(F_REG, 15 if portrait else 14)
    f_tile_t = font(F_BOLD, 20)
    f_tile_s = font(F_BOLD, 14)
    f_kpi_lbl = font(F_BOLD, 12)
    f_kpi_val = font(F_BOLD, 28)
    f_sm = font(F_BOLD, 14)
    f_sm_r = font(F_REG, 15)
    f_pct = font(F_BOLD, 34)
    f_badge_1 = font(F_BOLD, 13)
    f_badge_2 = font(F_BOLD, 16)
    f_slogan = font(F_BOLD, 44 if portrait else 52)
    f_outro_sub = font(F_BOLD, 20 if portrait else 20)

    def draw_particles(canvas, lt):
        ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(ov)
        for i in range(18):
            px = ((i * 193 + lt * (16 + (i % 4) * 5)) % (W + 40)) - 20
            py = (i * 127 + math.sin(lt * 1.5 + i) * 28) % H
            pr = 2 + (i % 3) * 1.6
            col = (96, 165, 250, 115) if i % 2 else (16, 185, 129, 95)
            d.ellipse([px - pr, py - pr, px + pr, py + pr], fill=col)
        canvas.alpha_composite(ov)

    def scene1(t):
        lt = t
        im = bg1.copy()
        draw_particles(im, lt)
        d = ImageDraw.Draw(im)
        cx, cy = W // 2, H // 2 - (20 if portrait else 10)

        pop = ease_out_back(prog(lt, 0.15, 0.9))
        bs = int((132 if portrait else 118) * max(0.01, pop))
        by = cy - (115 if portrait else 88)
        # Soft glow behind badge
        glow = Image.new("RGBA", (bs + 60, bs + 60), (0, 0, 0, 0))
        gd = ImageDraw.Draw(glow)
        gd.rounded_rectangle([30, 30, bs + 30, bs + 30], radius=30, fill=(59, 130, 246, 150))
        glow = glow.filter(ImageFilter.GaussianBlur(18))
        paste_centered(im, glow, cx, by)

        d.rounded_rectangle([cx - bs // 2, by - bs // 2, cx + bs // 2, by + bs // 2], radius=max(8, int(28 * pop)), fill=(255, 255, 255, 255))
        if logo_light_sm and pop > 0.25:
            ls = max(8, int(bs * 0.84))
            li = logo_light_sm.resize((ls, ls), Image.Resampling.LANCZOS)
            paste_centered(im, li, cx, by)

        tp = ease_out_cubic(prog(lt, 0.45, 1.15))
        ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        od = ImageDraw.Draw(ov)
        dy = int((1.0 - tp) * 28)
        od.text((cx, cy + (20 if portrait else 28) + dy), APP_NAME, font=f_h1_xl, fill=(255, 255, 255, int(255 * tp)), anchor="mm")

        lw = int((170 if portrait else 220) * ease_out_cubic(prog(lt, 0.8, 1.4)))
        if lw > 4:
            uy = cy + (78 if portrait else 86)
            od.rounded_rectangle([cx - lw // 2, uy, cx + lw // 2, uy + 6], radius=3, fill=(56, 189, 248, 255))

        sp = ease_out_cubic(prog(lt, 0.9, 1.6))
        od.text((cx, cy + (128 if portrait else 132)), f"{TEAM_NAME.upper()}  •  GIỚI THIỆU SẢN PHẨM", font=f_sub, fill=(191, 219, 254, int(255 * sp)), anchor="mm")
        im.alpha_composite(ov)
        return im

    def scene2(t):
        lt = t - 2.5
        im = bg2.copy()
        ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(ov)

        tx = 52 if portrait else 86
        ty = 155 if portrait else 225
        e1 = ease_out_cubic(prog(lt, 0.1, 0.75))
        a1 = int(255 * e1)
        dy = int((1 - e1) * 26)
        draw_pill(d, tx, ty - 62 + dy, "01  •  LỘ TRÌNH 4 TẦNG", f_pill, (255, 255, 255, int(42 * e1)), (255, 255, 255, a1), (255, 255, 255, int(90 * e1)))
        d.text((tx, ty + dy), "Kho Học Liệu", font=f_h1, fill=(255, 255, 255, a1))
        d.text((tx, ty + (80 if portrait else 86) + dy), "Thông Minh.", font=f_h1, fill=(147, 197, 253, a1))
        d.text((tx, ty + (176 if portrait else 188) + dy), "Lĩnh vực  →  Mức độ  →  Danh sách  →  Chi tiết", font=f_sub, fill=(239, 246, 255, int(235 * e1)))
        im.alpha_composite(ov)

        # Card
        ce = ease_out_back(prog(lt, 0.35, 1.05))
        cw = W - 96 if portrait else 540
        ch = 470 if portrait else 390
        card = Image.new("RGBA", (cw + 80, ch + 80), (0, 0, 0, 0))
        cd = ImageDraw.Draw(card)
        cd.rounded_rectangle([40, 52, cw + 40, ch + 52], radius=28, fill=(0, 0, 0, 80))
        card = card.filter(ImageFilter.GaussianBlur(14))
        cd = ImageDraw.Draw(card)
        cd.rounded_rectangle([40, 40, cw + 40, ch + 40], radius=26, fill=(255, 255, 255, 255))
        cd.text((70, 66), "Lĩnh vực đào tạo", font=f_card_t, fill=(15, 23, 42, 255))
        cd.text((70, 98), "4 lĩnh vực  •  128 học liệu sẵn sàng", font=f_card_s, fill=(100, 116, 139, 255))

        items = [
            ("CNTT", "48 học liệu", (239, 246, 255, 255), (29, 78, 216, 255), icons[0]),
            ("Toán", "32 học liệu", (236, 253, 245, 255), (4, 120, 87, 255), icons[1]),
            ("Ngoại ngữ", "27 học liệu", (255, 251, 235, 255), (180, 83, 9, 255), icons[2]),
            ("Kinh tế", "21 học liệu", (255, 241, 242, 255), (190, 18, 60, 255), icons[3]),
        ]
        gap = 16
        tw = (cw - 60 - gap) // 2
        th = (ch - 125 - gap) // 2
        for idx, (nm, cnt, bgc, fgc, ico) in enumerate(items):
            col, row = idx % 2, idx // 2
            ix = 70 + col * (tw + gap)
            iy = 135 + row * (th + gap)
            ie = clamp(ease_out_back(prog(lt, 0.5 + idx * 0.1, 1.05 + idx * 0.1)))
            if ie > 0.05:
                cd.rounded_rectangle([ix, iy, ix + tw, iy + th], radius=18, fill=bgc)
                if ico:
                    card.alpha_composite(ico, (ix + 16, iy + 16))
                cd.text((ix + 16, iy + th - 58), nm, font=f_tile_t, fill=(15, 23, 42, 255))
                cd.text((ix + 16, iy + th - 32), cnt, font=f_tile_s, fill=fgc)

        # Stamp badge
        be = clamp(ease_out_back(prog(lt, 1.2, 1.75)))
        if be > 0.1:
            bs = int(104 * be)
            badge = Image.new("RGBA", (bs + 16, bs + 16), (0, 0, 0, 0))
            bd = ImageDraw.Draw(badge)
            bd.ellipse([8, 8, bs + 8, bs + 8], fill=(220, 38, 38, 255))
            bd.ellipse([16, 16, bs, bs], outline=(254, 202, 202, 255), width=3)
            bd.text((bs // 2 + 8, bs // 2 - 2), "CHUẨN", font=f_badge_1, fill=(255, 255, 255, 255), anchor="mm")
            bd.text((bs // 2 + 8, bs // 2 + 18), "4 TẦNG", font=f_badge_2, fill=(255, 255, 255, 255), anchor="mm")
            badge = badge.rotate(10, resample=Image.Resampling.BICUBIC, expand=True)
            paste_centered(card, badge, cw - 26, ch + 4)

        rot = card.rotate(2.2 if not portrait else 1.5, resample=Image.Resampling.BICUBIC, expand=True)
        cx_c = W // 2 if portrait else W - cw // 2 - 82
        cy_c = 760 if portrait else H // 2 + 12
        paste_centered(im, rot, cx_c, cy_c + int((1.0 - clamp(ce)) * 40))
        return im

    def scene3(t):
        lt = t - 6.2
        im = bg3.copy()
        ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(ov)

        tx = 52 if portrait else 86
        ty = 150 if portrait else 205
        e1 = ease_out_cubic(prog(lt, 0.1, 0.7))
        a1 = int(255 * e1)
        dy = int((1 - e1) * 24)
        draw_pill(d, tx, ty - 62 + dy, "02  •  TIẾN ĐỘ & POMODORO", f_pill, (220, 252, 231, a1), (6, 95, 70, a1), (134, 239, 172, a1))
        d.text((tx, ty + dy), "Theo Dõi", font=f_h1, fill=(15, 23, 42, a1))
        d.text((tx, ty + (78 if portrait else 84) + dy), "Tập Trung.", font=f_h1, fill=(5, 150, 105, a1))
        d.text((tx, ty + (172 if portrait else 182) + dy), "Đặt lịch ôn tập  •  Đồng hồ Pomodoro 25 phút", font=f_sub, fill=(71, 85, 105, a1))

        # KPI pill
        ky = ty + (226 if portrait else 238) + dy
        d.rounded_rectangle([tx, ky, tx + 305, ky + 72], radius=16, fill=(15, 23, 42, a1))
        d.text((tx + 20, ky + 12), "PHIÊN TẬP TRUNG", font=f_kpi_lbl, fill=(148, 163, 184, a1))
        sec = max(0, 25 * 60 - int(lt * 12))
        d.text((tx + 20, ky + 30), f"{sec // 60:02d}:{sec % 60:02d}", font=f_kpi_val, fill=(52, 211, 153, a1))
        d.text((tx + 162, ky + 38), "14 ngày streak", font=f_sm, fill=(255, 255, 255, a1))

        # Chart card
        cw = W - 96 if portrait else 540
        ch = 440 if portrait else 385
        cx = 48 if portrait else W - cw - 82
        cy = 540 if portrait else (H - ch) // 2 + 12

        sh = Image.new("RGBA", (cw + 40, ch + 40), (0, 0, 0, 0))
        ImageDraw.Draw(sh).rounded_rectangle([20, 28, cw + 20, ch + 28], radius=26, fill=(15, 23, 42, 34))
        sh = sh.filter(ImageFilter.GaussianBlur(12))
        im.alpha_composite(sh, (cx - 20, cy - 20))

        d.rounded_rectangle([cx, cy, cx + cw, cy + ch], radius=26, fill=(255, 255, 255, 255), outline=(226, 232, 240, 255), width=2)
        d.text((cx + 30, cy + 26), "Thống kê học tập tuần này", font=f_card_t, fill=(15, 23, 42, 255))
        d.text((cx + 30, cy + 58), "+168% so với tuần trước", font=f_sm, fill=(5, 150, 105, 255))

        vals = [18, 32, 46, 62, 84]
        labels = ["T2", "T3", "T4", "T5", "T6"]
        bw = (cw - 120) // len(vals) - 18
        base_y = cy + ch - 54
        max_h = ch - 170
        for i, v in enumerate(vals):
            bp = ease_out_cubic(prog(lt, 0.35 + i * 0.14, 1.25 + i * 0.14))
            bh = max(10, int((v / 100.0) * max_h * bp))
            bx = cx + 48 + i * (bw + 24)
            by = base_y - bh
            col = (5, 150, 105, 255) if i == 4 else (52, 211, 153, 255)
            d.rounded_rectangle([bx, by, bx + bw, base_y], radius=12, fill=col)
            d.text((bx + bw // 2, by - 16), f"{int(v * bp)}p", font=f_sm, fill=(15, 23, 42, 255), anchor="mm")
            d.text((bx + bw // 2, base_y + 22), labels[i], font=f_sm, fill=(100, 116, 139, 255), anchor="mm")

        ap = ease_out_cubic(prog(lt, 0.85, 1.8))
        if ap > 0.02:
            x1, y1 = cx + 65, base_y - 56
            x2, y2 = x1 + int((cw - 140) * ap), y1 - int((max_h - 42) * ap)
            d.line([(x1, y1), (x2, y2)], fill=(5, 150, 105, 255), width=6)
            d.ellipse([x2 - 8, y2 - 8, x2 + 8, y2 + 8], fill=(5, 150, 105, 255))

        im.alpha_composite(ov)
        return im

    def scene4(t):
        lt = t - 9.8
        im = bg4.copy()
        ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(ov)

        tx = 52 if portrait else 86
        ty = 150 if portrait else 215
        e1 = ease_out_cubic(prog(lt, 0.1, 0.75))
        a1 = int(255 * e1)
        dy = int((1 - e1) * 26)
        draw_pill(d, tx, ty - 62 + dy, "03  •  TRỢ LÝ GEMINI AI", f_pill, (217, 119, 6, int(58 * e1)), (253, 230, 138, a1), (245, 158, 11, int(130 * e1)))
        d.text((tx, ty + dy), "Gemini AI", font=f_h1, fill=(255, 255, 255, a1))
        d.text((tx, ty + (80 if portrait else 86) + dy), "& Đọc TTS.", font=f_h1, fill=(245, 158, 11, a1))
        d.text((tx, ty + (176 if portrait else 188) + dy), "• Tóm tắt tự động   • Tạo trắc nghiệm   • Đọc văn bản", font=f_sub, fill=(203, 213, 225, a1))

        cw = W - 96 if portrait else 560
        ch = 430 if portrait else 360
        cx = 48 if portrait else W - cw - 80
        cy = 530 if portrait else (H - ch) // 2 + 12

        ca = int(255 * clamp(prog(lt, 0.25, 0.75)))
        d.rounded_rectangle([cx, cy, cx + cw, cy + ch], radius=26, fill=(20, 24, 38, int(235 * (ca / 255))), outline=(245, 158, 11, int(115 * (ca / 255))), width=2)
        d.text((cx + 30, cy + 28), "Phân tích học liệu tức thì", font=f_card_t, fill=(255, 255, 255, ca))

        # Donut ring
        dx, dy_c, dr = cx + 118, cy + ch // 2 + 24, 70
        dp = ease_out_cubic(prog(lt, 0.45, 1.55))
        box = [dx - dr, dy_c - dr, dx + dr, dy_c + dr]
        d.arc(box, 0, 360, fill=(255, 255, 255, 32), width=16)
        if dp > 0.01:
            d.arc(box, -90, -90 + int(360 * 0.94 * dp), fill=(245, 158, 11, 255), width=16)
        d.text((dx, dy_c - 6), f"{int(94 * dp)}%", font=f_pct, fill=(255, 255, 255, 255), anchor="mm")
        d.text((dx, dy_c + 24), "ĐỘ SÚC TÍCH", font=f_kpi_lbl, fill=(148, 163, 184, 255), anchor="mm")

        metrics = [
            ("Tóm tắt AI", 0.92, (245, 158, 11, 255)),
            ("Trắc nghiệm", 0.85, (251, 146, 60, 255)),
            ("Đọc TTS", 0.96, (56, 189, 248, 255)),
        ]
        bx = cx + 225
        bw = cw - 260
        for i, (lbl, pct, col) in enumerate(metrics):
            my = cy + 125 + i * 74
            mp = ease_out_cubic(prog(lt, 0.55 + i * 0.16, 1.45 + i * 0.16))
            d.text((bx, my), lbl, font=f_sm, fill=(226, 232, 240, 255))
            d.text((bx + bw, my), f"{int(pct * 100 * mp)}%", font=f_sm, fill=col, anchor="ra")
            d.rounded_rectangle([bx, my + 28, bx + bw, my + 40], radius=6, fill=(255, 255, 255, 28))
            fw = max(12, int(bw * pct * mp))
            d.rounded_rectangle([bx, my + 28, bx + fw, my + 40], radius=6, fill=col)

        im.alpha_composite(ov)
        return im

    def scene5(t):
        lt = t - 13.4
        im = bg5.copy()
        ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(ov)

        e0 = ease_out_cubic(prog(lt, 0.08, 0.6))
        a0 = int(255 * e0)
        d.text((W // 2, 112 if portrait else 78), "HỆ SINH THÁI KẾT NỐI", font=f_sm, fill=(94, 234, 212, a0), anchor="mm")
        d.text((W // 2, 158 if portrait else 128), "QUÉT QR  ×  FIREBASE SYNC", font=f_h2, fill=(255, 255, 255, a0), anchor="mm")

        cw = W - 96 if portrait else 515
        ch = 390 if portrait else 385
        gap = 36
        x1 = 48 if portrait else (W - (cw * 2 + gap)) // 2
        y1 = 235 if portrait else 210
        x2 = 48 if portrait else x1 + cw + gap
        y2 = y1 + ch + 30 if portrait else y1

        # Card 1: QR
        p1 = clamp(ease_out_back(prog(lt, 0.25, 0.9)))
        ca1 = int(230 * p1)
        d.rounded_rectangle([x1, y1, x1 + cw, y1 + ch], radius=24, fill=(13, 34, 40, ca1), outline=(45, 212, 191, int(120 * p1)), width=2)
        d.text((x1 + 28, y1 + 28), "01  •  QUÉT MÃ QR HỌC LIỆU", font=f_sm, fill=(45, 212, 191, int(255 * p1)))
        d.text((x1 + 28, y1 + 56), "Mở tài liệu trong 1 chạm", font=f_card_t, fill=(255, 255, 255, int(255 * p1)))

        qs = 185 if portrait else 195
        qx = x1 + cw // 2 - qs // 2
        qy = y1 + 114
        d.rounded_rectangle([qx - 14, qy - 14, qx + qs + 14, qy + qs + 14], radius=18, fill=(255, 255, 255, 255))
        cell = qs / 7.0
        pattern = ["1110111", "1010101", "1110111", "0001010", "1110101", "1010011", "1110110"]
        for r in range(7):
            for c in range(7):
                if pattern[r][c] == "1":
                    d.rounded_rectangle([qx + c * cell + 2, qy + r * cell + 2, qx + (c + 1) * cell - 2, qy + (r + 1) * cell - 2], radius=4, fill=(15, 23, 42, 255))
        scan_y = qy + ((math.sin(lt * 3.8) + 1.0) / 2.0) * qs
        d.line([(qx - 18, scan_y), (qx + qs + 18, scan_y)], fill=(20, 184, 166, 255), width=5)
        d.text((x1 + cw // 2, y1 + ch - 28), "Chia sẻ & tra cứu nhanh bằng camera", font=f_sm_r, fill=(153, 246, 228, 255), anchor="mm")

        # Card 2: Firebase Sync
        p2 = clamp(ease_out_back(prog(lt, 0.42, 1.05)))
        ca2 = int(230 * p2)
        d.rounded_rectangle([x2, y2, x2 + cw, y2 + ch], radius=24, fill=(13, 26, 48, ca2), outline=(96, 165, 250, int(120 * p2)), width=2)
        d.text((x2 + 28, y2 + 28), "02  •  ĐỒNG BỘ ĐÁM MÂY", font=f_sm, fill=(96, 165, 250, int(255 * p2)))
        d.text((x2 + 28, y2 + 56), "SQLite Offline ↔ Firebase", font=f_card_t, fill=(255, 255, 255, int(255 * p2)))

        ny = y2 + ch // 2 + 24
        lx, rx = x2 + 108, x2 + cw - 108
        for seg in range(lx + 52, rx - 52, 18):
            d.line([(seg, ny), (min(seg + 10, rx - 52), ny)], fill=(96, 165, 250, 130), width=4)
        dp = (lt * 0.9) % 1.0
        px = lx + 52 + (rx - lx - 104) * dp
        d.ellipse([px - 8, ny - 8, px + 8, ny + 8], fill=(56, 189, 248, 255))

        d.rounded_rectangle([lx - 48, ny - 48, lx + 48, ny + 48], radius=22, fill=(30, 41, 59, 255), outline=(56, 189, 248, 255), width=3)
        d.text((lx, ny - 6), "SQLite", font=f_tile_t, fill=(255, 255, 255, 255), anchor="mm")
        d.text((lx, ny + 18), "OFFLINE", font=f_kpi_lbl, fill=(148, 163, 184, 255), anchor="mm")

        d.rounded_rectangle([rx - 48, ny - 48, rx + 48, ny + 48], radius=22, fill=(30, 41, 59, 255), outline=(245, 158, 11, 255), width=3)
        d.text((rx, ny - 6), "Firebase", font=f_tile_t, fill=(255, 255, 255, 255), anchor="mm")
        d.text((rx, ny + 18), "REALTIME", font=f_kpi_lbl, fill=(252, 211, 77, 255), anchor="mm")

        d.text((x2 + cw // 2, y2 + ch - 28), "Đồng bộ tài khoản, tiến độ & lịch đọc", font=f_sm_r, fill=(191, 219, 254, 255), anchor="mm")

        im.alpha_composite(ov)
        return im

    def scene6(t):
        lt = t - 16.8
        cx, cy = W // 2, H // 2
        if lt < 1.7:
            im = bg6_light.copy()
            pop = clamp(ease_out_back(prog(lt, 0.05, 0.7)))
            if logo_light_lg and pop > 0.1:
                ls = max(16, int(logo_light_lg.width * pop))
                li = logo_light_lg.resize((ls, ls), Image.Resampling.LANCZOS)
                pad = int(18 * pop)
                card_s = ls + pad * 2
                lcard = Image.new("RGBA", (card_s + 48, card_s + 48), (0, 0, 0, 0))
                lcd = ImageDraw.Draw(lcard)
                lcd.rounded_rectangle([24, 30, card_s + 24, card_s + 30], radius=max(12, int(36 * pop)), fill=(37, 99, 235, 42))
                lcard = lcard.filter(ImageFilter.GaussianBlur(12))
                lcd = ImageDraw.Draw(lcard)
                lcd.rounded_rectangle([24, 24, card_s + 24, card_s + 24], radius=max(12, int(36 * pop)), fill=(255, 255, 255, 255), outline=(219, 234, 254, 255), width=2)
                # Clip owl corners smoothly by pasting inside rounded card
                lcard.alpha_composite(li, (24 + pad, 24 + pad))
                paste_centered(im, lcard, cx, cy - (96 if portrait else 74))
            ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
            d = ImageDraw.Draw(ov)
            tp = ease_out_cubic(prog(lt, 0.25, 0.85))
            a = int(255 * tp)
            d.text((cx, cy + (96 if portrait else 98)), SLOGAN, font=f_slogan, fill=(15, 23, 42, a), anchor="mm")
            pill_txt = f"THỰC HIỆN BỞI {TEAM_NAME.upper()}"
            bb = d.textbbox((0, 0), pill_txt, font=f_pill)
            pw = (bb[2] - bb[0]) + 40
            draw_pill(d, cx - pw // 2, cy + (142 if portrait else 144), pill_txt, f_pill, (21, 101, 216, a), (255, 255, 255, a))
            im.alpha_composite(ov)
            return im
        else:
            pt = lt - 1.7
            im = bg6_dark.copy()
            pop = ease_out_cubic(prog(pt, 0, 0.65))
            if logo_dark:
                tmp = logo_dark.copy()
                alpha = tmp.split()[3].point(lambda p: int(p * pop))
                tmp.putalpha(alpha)
                paste_centered(im, tmp, cx, cy - 22)
            ov = Image.new("RGBA", (W, H), (0, 0, 0, 0))
            d = ImageDraw.Draw(ov)
            a = int(255 * clamp(prog(pt, 0.15, 0.8)))
            d.text((cx, cy + (148 if portrait else 160)), f"{SLOGAN.upper()}   •   {TEAM_NAME.upper()}", font=f_outro_sub, fill=(147, 197, 253, a), anchor="mm")
            im.alpha_composite(ov)
            return im

    def render_frame(t):
        if t < 2.5:
            im = scene1(t)
        elif t < 6.2:
            im = scene2(t)
        elif t < 9.8:
            im = scene3(t)
        elif t < 13.4:
            im = scene4(t)
        elif t < 16.8:
            im = scene5(t)
        else:
            im = scene6(t)

        # Subtle white flash at scene cuts
        for c in (2.5, 6.2, 9.8, 13.4, 16.8):
            diff = abs(t - c)
            if diff < 0.14:
                alpha = int((1.0 - diff / 0.14) * 58)
                flash = Image.new("RGBA", (W, H), (255, 255, 255, alpha))
                im = Image.alpha_composite(im, flash)

        # Minimal progress bar
        d = ImageDraw.Draw(im)
        d.rectangle([0, H - 5, W, H], fill=(255, 255, 255, 55))
        d.rectangle([0, H - 5, int((t / DURATION) * W), H], fill=(21, 101, 216, 255))
        return im.convert("RGB")

    return render_frame


def encode_video(out_path, W, H, portrait=False):
    t0 = time.time()
    render_frame = build_renderer(W, H, portrait=portrait)
    ffmpeg = imageio_ffmpeg.get_ffmpeg_exe()
    cmd = [
        ffmpeg, "-y",
        "-f", "rawvideo",
        "-vcodec", "rawvideo",
        "-s", f"{W}x{H}",
        "-pix_fmt", "rgb24",
        "-r", str(FPS),
        "-i", "-",
        "-an",
        "-c:v", "libx264",
        "-preset", "medium",
        "-crf", "20",
        "-pix_fmt", "yuv420p",
        "-movflags", "+faststart",
        out_path,
    ]
    proc = subprocess.Popen(cmd, stdin=subprocess.PIPE, stdout=subprocess.DEVNULL, stderr=subprocess.PIPE)
    for f in range(TOTAL_FRAMES):
        t = f / FPS
        frame = render_frame(t)
        proc.stdin.write(frame.tobytes())
        if f in (30, 120, 230, 340, 450, 520, 580):
            # save preview snapshots for visual QA
            tag = "9x16" if portrait else "16x9"
            if f in (580,):
                frame.save(os.path.join(BASE, f"_qa_{tag}_f{f}.png"))
    proc.stdin.close()
    err = proc.stderr.read().decode("utf-8", errors="ignore")
    rc = proc.wait()
    if rc != 0:
        raise RuntimeError(f"ffmpeg failed ({rc}): {err[-500:]}")
    size_mb = os.path.getsize(out_path) / (1024 * 1024)
    print(f"DONE {os.path.basename(out_path)} ({W}x{H}, {TOTAL_FRAMES} frames) -> {size_mb:.2f} MB in {time.time() - t0:.1f}s")


if __name__ == "__main__":
    encode_video(os.path.join(BASE, "edutier_promo_16x9.mp4"), 1280, 720, portrait=False)
    encode_video(os.path.join(BASE, "edutier_promo_9x16.mp4"), 720, 1280, portrait=True)
