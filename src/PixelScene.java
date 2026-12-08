import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.image.BufferedImage;

/**
 * 닭 세계관의 연속 시간대(아침->정오->노을->밤), 5종류 배경, 공부방 앞단 책상/책,
 * 단일 레이어 좌우 금괴 피라미드 및 휴식 시 엎드린 낮잠 연출을 그리는 클래스
 */
public class PixelScene {

    private static final Color WALL_PLANK_LIGHT = new Color(176, 106, 56);
    private static final Color WALL_PLANK = new Color(148, 84, 40);
    private static final Color WALL_PLANK_DARK = new Color(114, 60, 26);

    private static final Color BRICK_BASE = new Color(164, 92, 46);
    private static final Color BRICK_ALT = new Color(144, 78, 38);
    private static final Color BRICK_MORTAR = new Color(102, 50, 22);

    // 아침 / 정오 / 노을 / 밤 하늘 키프레임 색상
    private static final Color SKY_TOP_MORN = new Color(122, 188, 240);
    private static final Color SKY_TOP_NOON = new Color(78, 182, 244);
    private static final Color SKY_TOP_SET = new Color(118, 92, 152);
    private static final Color SKY_TOP_NIGHT = new Color(18, 28, 62);

    private static final Color SKY_MID_MORN = new Color(176, 212, 238);
    private static final Color SKY_MID_NOON = new Color(122, 206, 250);
    private static final Color SKY_MID_SET = new Color(206, 126, 114);
    private static final Color SKY_MID_NIGHT = new Color(28, 42, 84);

    private static final Color SKY_HOR_MORN = new Color(248, 206, 172);
    private static final Color SKY_HOR_NOON = new Color(164, 228, 252);
    private static final Color SKY_HOR_SET = new Color(246, 144, 88);
    private static final Color SKY_HOR_NIGHT = new Color(44, 62, 112);

    private static final Color CLOUD_MORN = new Color(255, 244, 234);
    private static final Color CLOUD_NOON = new Color(255, 255, 255);
    private static final Color CLOUD_SET = new Color(255, 206, 174);
    private static final Color CLOUD_NIGHT = new Color(116, 134, 174);

    // 실내외 전체 밝기 살짝 보정용 틴트 (과하지 않게 은은함만 유지)
    private static final Color TINT_MORN = new Color(255, 216, 172, 10);
    private static final Color TINT_NOON = new Color(255, 255, 255, 0);
    private static final Color TINT_SET = new Color(232, 124, 66, 20);
    private static final Color TINT_NIGHT = new Color(16, 26, 58, 40);

    // 46개 단일 레이어 3D 금괴 슬롯: {side(0=왼쪽, 1=오른쪽 슈퍼카 앞), xOffInUnits, rowFromBottom}
    private static final int[][] GOLD_SLOTS = {
        {0, 0, 0}, {0, 10, 0}, {0, 20, 0}, {0, 5, 1}, {0, 15, 1},
        {0, 30, 0}, {0, 25, 1}, {0, 10, 2}, {0, 20, 2}, {0, 15, 3},
        {0, 40, 0}, {0, 35, 1}, {0, 30, 2}, {0, 25, 3}, {0, 20, 4},
        {1, 0, 0}, {1, 10, 0}, {1, 20, 0}, {1, 5, 1}, {1, 15, 1}, {1, 10, 2},
        {0, 50, 0}, {0, 45, 1}, {0, 40, 2}, {0, 35, 3}, {0, 30, 4}, {0, 25, 5},
        {1, 30, 0}, {1, 25, 1}, {1, 20, 2}, {1, 15, 3},
        {0, 60, 0}, {0, 55, 1}, {0, 50, 2}, {0, 45, 3}, {0, 40, 4}, {0, 35, 5}, {0, 30, 6},
        {1, 40, 0}, {1, 35, 1}, {1, 30, 2}, {1, 25, 3}, {1, 20, 4},
        {1, 52, 0}, {1, 62, 0}, {1, 57, 1}
    };

    private static double normalizePhase(double phase) {
        double p = phase - Math.floor(phase);
        if (p < 0.0) {
            p = p + 1.0;
        }
        return p;
    }

    private static int lerpInt(int a, int b, double t) {
        if (t <= 0.0) {
            return a;
        }
        if (t >= 1.0) {
            return b;
        }
        return a + (int) Math.round((double) (b - a) * t);
    }

    private static Color lerpColor(Color c1, Color c2, double t) {
        int r = lerpInt(c1.getRed(), c2.getRed(), t);
        int gr = lerpInt(c1.getGreen(), c2.getGreen(), t);
        int b = lerpInt(c1.getBlue(), c2.getBlue(), t);
        int a = lerpInt(c1.getAlpha(), c2.getAlpha(), t);
        return new Color(r, gr, b, a);
    }

    private static Color sampleCycleColor(double phase,
            Color morning, Color noon, Color sunset, Color night) {
        double p = normalizePhase(phase);
        if (p < 0.25) {
            return lerpColor(morning, noon, p / 0.25);
        }
        if (p < 0.50) {
            return lerpColor(noon, sunset, (p - 0.25) / 0.25);
        }
        if (p < 0.75) {
            return lerpColor(sunset, night, (p - 0.50) / 0.25);
        }
        return lerpColor(night, morning, (p - 0.75) / 0.25);
    }

    private static double computeNightFactor(double phase) {
        double p = normalizePhase(phase);
        if (p >= 0.50 && p < 0.75) {
            return (p - 0.50) / 0.25;
        }
        if (p >= 0.75) {
            return 1.0 - (p - 0.75) / 0.25;
        }
        return 0.0;
    }

    /**
     * 창문이나 열린 하늘 영역에 아침->정오->노을->밤 그라데이션, 해/초승달 이동, 별, 구름을 그린다.
     */
    private static void drawDynamicSky(Graphics2D g, int sx, int sy, int sw, int sh,
            double dayPhase, int tick, int u, boolean openSky) {
        if (sw <= 0 || sh <= 0) {
            return;
        }
        double p = normalizePhase(dayPhase);
        double nightFactor = computeNightFactor(p);

        Color top = sampleCycleColor(p, SKY_TOP_MORN, SKY_TOP_NOON, SKY_TOP_SET, SKY_TOP_NIGHT);
        Color mid = sampleCycleColor(p, SKY_MID_MORN, SKY_MID_NOON, SKY_MID_SET, SKY_MID_NIGHT);
        Color hor = sampleCycleColor(p, SKY_HOR_MORN, SKY_HOR_NOON, SKY_HOR_SET, SKY_HOR_NIGHT);

        Shape oldClip = g.getClip();
        g.clipRect(sx, sy, sw, sh);

        int b1 = sh / 3;
        int b2 = (sh * 2) / 3;
        g.setColor(top);
        g.fillRect(sx, sy, sw, b1 + 1);
        g.setColor(mid);
        g.fillRect(sx, sy + b1, sw, b2 - b1 + 1);
        g.setColor(hor);
        g.fillRect(sx, sy + b2, sw, sh - b2);

        // 밤하늘 별 반짝임 (순수 fillRect)
        if (nightFactor > 0.08) {
            int starCount = 5;
            if (openSky) {
                starCount = 12;
            }
            for (int i = 0; i < starCount; i = i + 1) {
                int rx = ((i * 73 + 17) % 97);
                int ry = ((i * 41 + 11) % 64);
                int starX = sx + u * 2 + (rx * Math.max(1, sw - u * 4)) / 100;
                int starY = sy + u * 2 + (ry * Math.max(1, sh - u * 6)) / 100;
                int twinkle = 140 + ((tick / 5 + i) % 3) * 45;
                int alpha = (int) (nightFactor * (double) twinkle);
                if (alpha > 255) {
                    alpha = 255;
                }
                g.setColor(new Color(255, 250, 215, alpha));
                g.fillRect(starX, starY, u, u);
            }
        }

        // 이동하는 픽셀 태양 (아침 0.94 -> 정오 0.25 -> 노을 0.58)
        double sunShifted = p - 0.94;
        if (sunShifted < 0.0) {
            sunShifted = sunShifted + 1.0;
        }
        double sunSpan = 0.64;
        if (sunShifted >= 0.0 && sunShifted <= sunSpan) {
            double prog = sunShifted / sunSpan;
            int sunSize = u * 8;
            if (openSky) {
                sunSize = u * 16;
            }
            double arc = 1.0 - (2.0 * prog - 1.0) * (2.0 * prog - 1.0);
            int sunX = sx + (int) Math.round((0.12 + prog * 0.76) * (double) sw) - sunSize / 2;
            int maxLift = Math.max(u * 2, sh - sunSize - u * 3);
            int sunY = sy + sh - sunSize - u - (int) Math.round(arc * (double) maxLift);

            Color sunOuter = lerpColor(new Color(255, 198, 72), new Color(255, 128, 62),
                    Math.abs(prog - 0.5) * 1.4);
            Color sunInner = lerpColor(new Color(255, 246, 178), new Color(255, 206, 118),
                    Math.abs(prog - 0.5) * 1.2);
            if (openSky) {
                g.setColor(sunOuter);
                g.fillRect(sunX + u * 3, sunY, sunSize - u * 6, sunSize);
                g.fillRect(sunX, sunY + u * 3, sunSize, sunSize - u * 6);
                g.setColor(new Color(255, 226, 108));
                g.fillRect(sunX + u * 2, sunY + u * 2, sunSize - u * 4, sunSize - u * 4);
                g.setColor(sunInner);
                g.fillRect(sunX + u * 4, sunY + u * 4, sunSize - u * 8, sunSize - u * 8);
            } else {
                g.setColor(sunOuter);
                g.fillRect(sunX + u, sunY, sunSize - u * 2, sunSize);
                g.fillRect(sunX, sunY + u, sunSize, sunSize - u * 2);
                g.setColor(sunInner);
                g.fillRect(sunX + u * 2, sunY + u * 2, sunSize - u * 4, sunSize - u * 4);
            }
        }

        // 밤하늘을 가로지르는 픽셀 초승달 (0.55 ~ 0.96)
        if (nightFactor > 0.06 && p >= 0.54 && p <= 0.96) {
            double mProg = (p - 0.54) / 0.42;
            int moonSize = u * 7;
            if (openSky) {
                moonSize = u * 12;
            }
            double arcM = 1.0 - (2.0 * mProg - 1.0) * (2.0 * mProg - 1.0);
            int moonX = sx + (int) Math.round((0.16 + mProg * 0.68) * (double) sw) - moonSize / 2;
            int maxLiftM = Math.max(u * 2, sh - moonSize - u * 4);
            int moonY = sy + sh - moonSize - u * 2 - (int) Math.round(arcM * (double) maxLiftM);
            int mAlpha = (int) Math.min(255.0, nightFactor * 320.0);
            Color moonCol = new Color(255, 246, 186, mAlpha);
            g.setColor(moonCol);
            if (openSky) {
                g.fillRect(moonX + u * 2, moonY, u * 6, u * 2);
                g.fillRect(moonX, moonY + u * 2, u * 4, u * 7);
                g.fillRect(moonX + u * 2, moonY + u * 9, u * 6, u * 2);
                g.fillRect(moonX + u * 7, moonY + u * 8, u * 2, u * 2);
            } else {
                g.fillRect(moonX + u, moonY, u * 4, u);
                g.fillRect(moonX, moonY + u, u * 2, u * 4);
                g.fillRect(moonX + u, moonY + u * 5, u * 4, u);
            }
        }

        // 시간대 색감에 물드는 구름
        Color cloudCol = sampleCycleColor(p, CLOUD_MORN, CLOUD_NOON, CLOUD_SET, CLOUD_NIGHT);
        int shift = (tick / 14) % (u * 5 + 1);
        if (openSky) {
            drawPixelCloud(g, sx + u * 34 + shift, sy + u * 6, u, cloudCol, top);
            drawPixelCloud(g, sx + sw / 2 + u * 18 - shift / 2, sy + u * 12, u, cloudCol, top);
        } else {
            g.setColor(cloudCol);
            g.fillRect(sx + u * 3 + shift, sy + u * 5, u * 8, u * 2);
            g.fillRect(sx + u * 4 + shift, sy + u * 4, u * 5, u);
            if (sw >= u * 18) {
                g.fillRect(sx + sw - u * 12, sy + sh - u * 8, u * 7, u * 2);
            }
        }

        g.setClip(oldClip);
    }

    /**
     * 전체 나무 액자 프레임을 그린다.
     */
    public static void drawWoodFrame(Graphics2D g, int x, int y, int w, int h, int u) {
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(x, y, w, h);

        g.setColor(PixelTheme.WOOD);
        g.fillRect(x + u, y + u, w - u * 2, h - u * 2);

        g.setColor(PixelTheme.WOOD_LIGHT);
        g.fillRect(x + u, y + u, w - u * 2, u);
        g.fillRect(x + u, y + u, u, h - u * 2);

        g.setColor(PixelTheme.WOOD_DARK);
        g.fillRect(x + u, y + h - u * 2, w - u * 2, u);
        g.fillRect(x + w - u * 2, y + u, u, h - u * 2);

        g.setColor(PixelTheme.PARCHMENT);
        g.fillRect(x + u, y + u, u, u);
        g.fillRect(x + w - u * 2, y + u, u, u);
        g.fillRect(x + u, y + h - u * 2, u, u);
        g.fillRect(x + w - u * 2, y + h - u * 2, u, u);

        int ix = x + u * 3;
        int iy = y + u * 3;
        int iw = w - u * 6;
        int ih = h - u * 6;
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(ix - u, iy - u, iw + u * 2, ih + u * 2);
    }

    /**
     * 캐릭터 뒤에 그려지는 배경 레이어(방, 창문, 책장, 의자, 칠판, 도시 뷰, 해변, 금괴, 슈퍼카 등)를 그린다.
     */
    public static void drawBackground(Graphics2D g, int x, int y, int w, int h,
            int lifeStage, int goldBarCount, boolean isResting, double dayPhase, int tick, int u) {
        drawBackground(g, x, y, w, h, lifeStage, goldBarCount, isResting, dayPhase, tick, u, true);
    }

    /**
     * 정적 슈퍼카 표시 여부를 제어하며 배경 레이어를 그린다.
     */
    public static void drawBackground(Graphics2D g, int x, int y, int w, int h,
            int lifeStage, int goldBarCount, boolean isResting, double dayPhase, int tick, int u,
            boolean showStaticSupercar) {
        drawWoodFrame(g, x, y, w, h, u);

        int ix = x + u * 3;
        int iy = y + u * 3;
        int iw = w - u * 6;
        int ih = h - u * 6;
        int midX = ix + iw / 2;
        int floorY = iy + (int) (ih * 0.67);

        if (lifeStage <= 3) {
            drawCozyRoom(g, ix, iy, iw, ih, floorY, isResting, dayPhase, tick, u);
        } else if (lifeStage <= 7) {
            drawStudyBackground(g, ix, iy, iw, ih, floorY, midX, isResting, dayPhase, tick, u);
        } else if (lifeStage <= 10) {
            drawSchoolBackground(g, ix, iy, iw, ih, floorY, midX, dayPhase, tick, u);
        } else if (lifeStage <= 14) {
            int cashLevel = 0;
            if (lifeStage == 12) {
                cashLevel = 1;
            } else if (lifeStage == 13) {
                cashLevel = 2;
            } else if (lifeStage == 14) {
                cashLevel = 3;
            }
            drawOfficeBackground(g, ix, iy, iw, ih, floorY, midX, cashLevel, dayPhase, tick, u);
        } else {
            drawResortBackground(g, ix, iy, iw, ih, floorY, midX,
                    goldBarCount, showStaticSupercar, isResting, dayPhase, tick, u);
        }
    }

    /**
     * 캐릭터 앞에 그려지는 전경(책상/책/스탠드, 시간대별 미세 밝기 보정, 휴식 Zzz/배지)을 그린다.
     */
    public static void drawForeground(Graphics2D g, int x, int y, int w, int h,
            int lifeStage, int studyBookCount, boolean isResting, double dayPhase, int tick, int u) {
        drawForeground(g, x, y, w, h, lifeStage, studyBookCount, isResting, dayPhase, tick, u, true);
    }

    /**
     * 공부방 책상 앞 날개 표시 여부를 제어하며 전경 레이어를 그린다.
     */
    public static void drawForeground(Graphics2D g, int x, int y, int w, int h,
            int lifeStage, int studyBookCount, boolean isResting, double dayPhase, int tick, int u,
            boolean showDeskWings) {
        drawForeground(g, x, y, w, h, lifeStage, studyBookCount, isResting,
                dayPhase, tick, u, showDeskWings, "휴식 중");
    }

    /**
     * 공부방 책상 앞 날개 표시 여부와 휴식 배지 문구를 제어하며 전경 레이어를 그린다.
     */
    public static void drawForeground(Graphics2D g, int x, int y, int w, int h,
            int lifeStage, int studyBookCount, boolean isResting, double dayPhase, int tick, int u,
            boolean showDeskWings, String restBadgeText) {
        int ix = x + u * 3;
        int iy = y + u * 3;
        int iw = w - u * 6;
        int ih = h - u * 6;
        int midX = ix + iw / 2;
        int floorY = iy + (int) (ih * 0.67);

        if (lifeStage >= 4 && lifeStage <= 7) {
            drawStudyForegroundDesk(g, ix, iy, iw, ih, floorY, midX,
                    studyBookCount, isResting, dayPhase, tick, u, showDeskWings);
        }

        // 닭 세계관 시간대(아침->정오->노을->밤)에 따른 자연스럽고 약한 분위기 밝기 보정
        Color ambientTint = sampleCycleColor(dayPhase,
                TINT_MORN, TINT_NOON, TINT_SET, TINT_NIGHT);
        if (ambientTint.getAlpha() > 0) {
            g.setColor(ambientTint);
            g.fillRect(ix, iy, iw, ih);
        }

        if (isResting) {
            drawRestOverlay(g, ix, iy, iw, ih, floorY, midX, lifeStage, dayPhase, tick, u, restBadgeText);
        }
    }

    private static void drawWoodPlanksWall(Graphics2D g, int ix, int iy, int iw, int floorY, int u) {
        g.setColor(WALL_PLANK);
        g.fillRect(ix, iy, iw, floorY - iy);

        int plankW = u * 12;
        int idx = 0;
        for (int px = ix; px < ix + iw; px = px + plankW) {
            g.setColor(WALL_PLANK_LIGHT);
            g.fillRect(px, iy, u, floorY - iy);
            g.setColor(WALL_PLANK_DARK);
            g.fillRect(px + plankW - u, iy, u, floorY - iy);
            if (idx % 2 == 0) {
                g.fillRect(px + u * 3, iy + u * 18, u * 6, u);
            } else {
                g.fillRect(px + u * 4, iy + u * 30, u * 5, u);
            }
            idx = idx + 1;
        }

        g.setColor(WALL_PLANK_DARK);
        g.fillRect(ix, iy, iw, u * 4);
        g.setColor(PixelTheme.WOOD);
        g.fillRect(ix, iy + u * 4, iw, u * 2);

        g.setColor(WALL_PLANK_DARK);
        g.fillRect(ix, floorY - u * 4, iw, u * 4);
        g.setColor(WALL_PLANK_LIGHT);
        g.fillRect(ix, floorY - u * 4, iw, u);
    }

    private static void drawBrickFloor(Graphics2D g, int ix, int floorY, int iw, int iy, int ih, int u) {
        int floorH = iy + ih - floorY;
        g.setColor(BRICK_MORTAR);
        g.fillRect(ix, floorY, iw, floorH);

        int brickH = u * 8;
        int brickW = u * 18;
        int rowIdx = 0;
        for (int by = floorY + u; by < iy + ih; by = by + brickH) {
            int offset = 0;
            if (rowIdx % 2 == 1) {
                offset = -(brickW / 2);
            }
            int colIdx = 0;
            for (int bx = ix + offset; bx < ix + iw; bx = bx + brickW) {
                int drawX = Math.max(ix, bx + u);
                int rightEdge = Math.min(ix + iw, bx + brickW);
                int drawW = rightEdge - drawX;
                int drawH = Math.min(brickH - u, iy + ih - by);
                if (drawW > 0 && drawH > 0) {
                    if ((rowIdx + colIdx) % 3 == 0) {
                        g.setColor(BRICK_ALT);
                    } else {
                        g.setColor(BRICK_BASE);
                    }
                    g.fillRect(drawX, by, drawW, drawH);
                    g.setColor(new Color(184, 108, 58));
                    g.fillRect(drawX, by, drawW, u);
                }
                colIdx = colIdx + 1;
            }
            rowIdx = rowIdx + 1;
        }
    }

    private static void drawFramedWindow(Graphics2D g, int wx, int wy, int ww, int wh,
            int floorY, int u, boolean withCurtains, boolean withSunbeams, double dayPhase, int tick) {
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(wx - u * 2, wy - u * 2, ww + u * 4, wh + u * 4);
        g.setColor(PixelTheme.WOOD_DARK);
        g.fillRect(wx - u, wy - u, ww + u * 2, wh + u * 2);

        drawDynamicSky(g, wx, wy, ww, wh, dayPhase, tick, u, false);

        g.setColor(PixelTheme.WOOD);
        g.fillRect(wx + ww / 2 - u / 2, wy, u, wh);
        g.fillRect(wx, wy + wh / 2 - u / 2, ww, u);

        if (withCurtains) {
            int cw = u * 5;
            g.setColor(new Color(246, 228, 192));
            g.fillRect(wx, wy, cw, wh);
            g.fillRect(wx + ww - cw, wy, cw, wh);
            g.setColor(new Color(214, 186, 140));
            g.fillRect(wx + cw - u, wy, u, wh);
            g.fillRect(wx + ww - cw, wy, u, wh);
        }

        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(wx - u * 3, wy + wh + u, ww + u * 6, u * 4);
        g.setColor(PixelTheme.WOOD);
        g.fillRect(wx - u * 2, wy + wh + u * 2, ww + u * 4, u * 2);

        double nightFactor = computeNightFactor(dayPhase);
        if (withSunbeams && nightFactor < 0.72) {
            int beamAlpha = (int) ((1.0 - nightFactor / 0.72) * 40.0);
            Color beamColor = sampleCycleColor(dayPhase,
                    new Color(255, 240, 196, beamAlpha),
                    new Color(255, 246, 206, beamAlpha),
                    new Color(255, 178, 114, beamAlpha),
                    new Color(255, 178, 114, 0));
            if (beamColor.getAlpha() > 2) {
                double p = normalizePhase(dayPhase);
                int dirStep = u * 3;
                if (p > 0.35 && p < 0.65) {
                    dirStep = -u * 2;
                }
                g.setColor(beamColor);
                for (int s = 0; s < 6; s = s + 1) {
                    int beamX = wx + s * dirStep;
                    int beamY = wy + wh + u * 5 + s * u * 5;
                    int beamH = u * 5;
                    if (beamY + beamH <= floorY + u * 6) {
                        g.fillRect(beamX, beamY, ww - u * 2, beamH);
                    }
                }
            }
        }
    }

    private static void drawCozyRoom(Graphics2D g, int ix, int iy, int iw, int ih,
            int floorY, boolean isResting, double dayPhase, int tick, int u) {
        drawWoodPlanksWall(g, ix, iy, iw, floorY, u);
        drawBrickFloor(g, ix, floorY, iw, iy, ih, u);

        drawFramedWindow(g, ix + u * 14, iy + u * 12, u * 28, u * 26,
                floorY, u, true, !isResting, dayPhase, tick);

        int picX = ix + iw - u * 32;
        int picY = iy + u * 14;
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(picX - u, picY - u, u * 20, u * 15);
        g.setColor(PixelTheme.WOOD);
        g.fillRect(picX, picY, u * 18, u * 13);
        g.setColor(new Color(148, 208, 242));
        g.fillRect(picX + u * 2, picY + u * 2, u * 14, u * 9);
        g.setColor(new Color(74, 152, 82));
        g.fillRect(picX + u * 2, picY + u * 7, u * 14, u * 4);
        g.setColor(new Color(252, 214, 92));
        g.fillRect(picX + u * 11, picY + u * 3, u * 3, u * 3);

        BufferedImage plant = PixelSprites.getPottedPlant();
        int pw = plant.getWidth() * u;
        int ph = plant.getHeight() * u;
        g.drawImage(plant, ix + iw - pw - u * 8, floorY + u * 6 - ph, pw, ph, null);
    }

    private static void drawStudyBackground(Graphics2D g, int ix, int iy, int iw, int ih,
            int floorY, int midX, boolean isResting, double dayPhase, int tick, int u) {
        drawWoodPlanksWall(g, ix, iy, iw, floorY, u);

        g.setColor(new Color(182, 124, 72));
        g.fillRect(ix, floorY, iw, iy + ih - floorY);
        g.setColor(new Color(148, 96, 52));
        for (int fy = floorY + u * 6; fy < iy + ih; fy = fy + u * 6) {
            g.fillRect(ix, fy, iw, u);
        }

        drawFramedWindow(g, ix + u * 12, iy + u * 9, u * 28, u * 24,
                floorY, u, true, !isResting, dayPhase, tick);

        int shelfW = u * 34;
        int shelfH = u * 34;
        int shelfX = ix + u * 4;
        int shelfY = floorY - shelfH + u * 2;
        if (shelfX + shelfW < midX - u * 28) {
            g.setColor(PixelTheme.OUTLINE);
            g.fillRect(shelfX - u, shelfY - u, shelfW + u * 2, shelfH + u * 2);
            g.setColor(WALL_PLANK_DARK);
            g.fillRect(shelfX, shelfY, shelfW, shelfH);

            g.setColor(PixelTheme.WOOD);
            g.fillRect(shelfX, shelfY, shelfW, u * 3);
            g.fillRect(shelfX, shelfY + u * 14, shelfW, u * 3);
            g.fillRect(shelfX, shelfY + u * 28, shelfW, u * 3);
            g.fillRect(shelfX, shelfY, u * 2, shelfH);
            g.fillRect(shelfX + shelfW - u * 2, shelfY, u * 2, shelfH);

            Color[] spineColors = {
                new Color(196, 68, 62), new Color(68, 128, 198),
                new Color(74, 156, 94), new Color(224, 174, 62),
                new Color(168, 86, 154), new Color(228, 122, 56)
            };
            for (int b = 0; b < 6; b = b + 1) {
                int bh1 = u * (8 + (b % 3));
                int bh2 = u * (9 + ((b + 1) % 3));
                g.setColor(spineColors[b]);
                g.fillRect(shelfX + u * 3 + b * u * 4 + b, shelfY + u * 14 - bh1, u * 4, bh1);
                g.setColor(spineColors[(b + 3) % 6]);
                g.fillRect(shelfX + u * 3 + b * u * 4 + b, shelfY + u * 28 - bh2, u * 4, bh2);
            }

            g.setColor(new Color(178, 98, 56));
            g.fillRect(shelfX + shelfW - u * 10, shelfY - u * 4, u * 7, u * 4);
            g.setColor(new Color(72, 162, 78));
            g.fillRect(shelfX + shelfW - u * 11, shelfY - u * 7, u * 9, u * 4);
            g.fillRect(shelfX + shelfW - u * 4, shelfY - u * 4, u * 3, u * 6);
        }

        int pinW = u * 28;
        int pinH = u * 18;
        int pinX = ix + iw - pinW - u * 10;
        int pinY = iy + u * 12;
        if (pinX > midX + u * 26) {
            g.setColor(PixelTheme.OUTLINE);
            g.fillRect(pinX - u, pinY - u, pinW + u * 2, pinH + u * 2);
            g.setColor(PixelTheme.WOOD);
            g.fillRect(pinX, pinY, pinW, pinH);
            g.setColor(new Color(206, 162, 102));
            g.fillRect(pinX + u * 2, pinY + u * 2, pinW - u * 4, pinH - u * 4);
            g.setColor(PixelTheme.PARCHMENT_LIGHT);
            g.fillRect(pinX + u * 4, pinY + u * 4, u * 8, u * 8);
            g.setColor(new Color(252, 224, 134));
            g.fillRect(pinX + u * 14, pinY + u * 5, u * 9, u * 7);
            g.setColor(new Color(214, 62, 62));
            g.fillRect(pinX + u * 7, pinY + u * 4, u * 2, u * 2);
            g.fillRect(pinX + u * 18, pinY + u * 5, u * 2, u * 2);
        }

        int chairW = u * 36;
        int chairX = midX - chairW / 2;
        int chairTopY = floorY - u * 26;
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(chairX - u, chairTopY - u, chairW + u * 2, u * 28);
        g.setColor(PixelTheme.WOOD_DARK);
        g.fillRect(chairX, chairTopY, chairW, u * 26);
        g.setColor(new Color(194, 96, 76));
        g.fillRect(chairX + u * 3, chairTopY + u * 3, chairW - u * 6, u * 18);
        g.setColor(new Color(224, 128, 102));
        g.fillRect(chairX + u * 4, chairTopY + u * 4, chairW - u * 8, u * 2);
    }

    private static void drawStudyForegroundDesk(Graphics2D g, int ix, int iy, int iw, int ih,
            int floorY, int midX, int bookCount, boolean isResting, double dayPhase,
            int tick, int u, boolean showDeskWings) {
        int deskW = Math.min(u * 146, iw - u * 12);
        int deskX = midX - deskW / 2;
        int surfaceTopY = floorY - u * 2;
        int surfaceH = u * 8;
        int frontLipY = surfaceTopY + surfaceH;
        int deskBottomY = iy + ih - u;

        int bodyH = deskBottomY - frontLipY;
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(deskX, surfaceTopY - u, deskW, deskBottomY - surfaceTopY + u);

        g.setColor(PixelTheme.WOOD_LIGHT);
        g.fillRect(deskX + u, surfaceTopY, deskW - u * 2, surfaceH);
        g.setColor(new Color(238, 178, 108));
        g.fillRect(deskX + u, surfaceTopY, deskW - u * 2, u * 2);

        // 밤/노을에는 스탠드 불빛이 조금 더 따뜻하게 퍼짐
        int lampAnchorX = deskX + deskW - u * 20;
        double nightFactor = computeNightFactor(dayPhase);
        if (!isResting && deskW > u * 80) {
            int lampAlpha1 = 62 + (int) (nightFactor * 48.0);
            int lampAlpha2 = 40 + (int) (nightFactor * 36.0);
            g.setColor(new Color(255, 232, 134, lampAlpha1));
            g.fillRect(lampAnchorX - u * 14, surfaceTopY + u * 2, u * 28, surfaceH - u * 2);
            g.setColor(new Color(255, 244, 178, lampAlpha2));
            g.fillRect(lampAnchorX - u * 20, surfaceTopY + u * 4, u * 36, surfaceH - u * 4);
        }

        g.setColor(PixelTheme.WOOD);
        g.fillRect(deskX + u, frontLipY, deskW - u * 2, u * 4);
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(deskX, frontLipY - u, deskW, u);

        int sidePanelW = Math.min(u * 32, deskW / 4);
        int kneeTopY = frontLipY + u * 4;
        int kneeH = bodyH - u * 4;
        if (kneeH > u * 4) {
            g.setColor(PixelTheme.WOOD_DARK);
            g.fillRect(deskX + u, kneeTopY, sidePanelW, kneeH);
            g.fillRect(deskX + deskW - u - sidePanelW, kneeTopY, sidePanelW, kneeH);

            g.setColor(new Color(62, 34, 18));
            g.fillRect(deskX + u + sidePanelW, kneeTopY,
                    deskW - u * 2 - sidePanelW * 2, kneeH);

            g.setColor(PixelTheme.WOOD);
            g.fillRect(deskX + u * 3, kneeTopY + u * 2, sidePanelW - u * 4, u * 8);
            g.fillRect(deskX + deskW - sidePanelW + u, kneeTopY + u * 2, sidePanelW - u * 4, u * 8);
            g.setColor(new Color(238, 194, 78));
            g.fillRect(deskX + u * 3 + (sidePanelW - u * 8) / 2, kneeTopY + u * 5, u * 4, u * 2);
            g.fillRect(deskX + deskW - sidePanelW + u + (sidePanelW - u * 8) / 2,
                    kneeTopY + u * 5, u * 4, u * 2);
        }

        int noteW = u * 22;
        int noteH = u * 6;
        int noteX = midX - noteW / 2;
        int noteY = surfaceTopY + u;
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(noteX - u, noteY - u, noteW + u * 2, noteH + u * 2);
        g.setColor(PixelTheme.PARCHMENT_LIGHT);
        g.fillRect(noteX, noteY, noteW, noteH);
        g.setColor(PixelTheme.WOOD_DARK);
        g.fillRect(midX - u / 2, noteY, u, noteH);
        g.setColor(new Color(142, 134, 122));
        g.fillRect(noteX + u * 2, noteY + u * 2, u * 6, u);
        g.fillRect(noteX + u * 2, noteY + u * 4, u * 7, u);
        g.fillRect(midX + u * 2, noteY + u * 2, u * 6, u);
        g.fillRect(midX + u * 2, noteY + u * 4, u * 5, u);

        // 책상 앞 날개(전환 이동 중일 때는 숨겨 공중에 날개가 남지 않게 처리)
        if (showDeskWings) {
            if (isResting) {
                g.setColor(PixelTheme.OUTLINE);
                g.fillRect(midX - u * 16, surfaceTopY - u, u * 10, u * 4);
                g.fillRect(midX + u * 6, surfaceTopY - u, u * 10, u * 4);
                g.setColor(Color.WHITE);
                g.fillRect(midX - u * 15, surfaceTopY, u * 8, u * 2);
                g.fillRect(midX + u * 7, surfaceTopY, u * 8, u * 2);
            } else {
                g.setColor(PixelTheme.OUTLINE);
                g.fillRect(noteX - u * 8, surfaceTopY - u, u * 6, u * 4);
                g.fillRect(noteX + noteW + u * 2, surfaceTopY - u, u * 6, u * 4);
                g.setColor(Color.WHITE);
                g.fillRect(noteX - u * 7, surfaceTopY, u * 4, u * 2);
                g.fillRect(noteX + noteW + u * 3, surfaceTopY, u * 4, u * 2);
            }
        }

        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(noteX + noteW + u * 9, noteY + u * 3, u * 6, u * 2);
        g.setColor(new Color(248, 206, 72));
        g.fillRect(noteX + noteW + u * 10, noteY + u * 3, u * 4, u * 2);

        int bookBaseX = deskX + u * 4;
        int bookMaxX = midX - u * 23;
        Color[] spineColors = {
            new Color(196, 62, 58), new Color(58, 114, 198),
            new Color(64, 156, 94), new Color(224, 172, 58),
            new Color(152, 84, 174), new Color(46, 158, 166),
            new Color(224, 98, 76), new Color(56, 82, 138)
        };
        Color[] darkSpineColors = {
            new Color(142, 38, 36), new Color(36, 76, 142),
            new Color(42, 108, 64), new Color(168, 120, 32),
            new Color(108, 54, 128), new Color(28, 112, 118),
            new Color(168, 62, 48), new Color(36, 54, 96)
        };
        int[] leftOffsets = {0, 1, 2, 1, 2};
        int leftLimit = Math.min(5, bookCount);
        if (bookBaseX + u * 20 <= bookMaxX) {
            for (int b = 0; b < leftLimit; b = b + 1) {
                int bx = bookBaseX + leftOffsets[b] * u;
                int bw = u * (22 - b);
                int by = surfaceTopY + u - b * (u * 5);
                drawDeskBook(g, bx, by, bw, u * 5, spineColors[b], darkSpineColors[b], u);
            }
            if (leftLimit >= 3) {
                g.setColor(new Color(238, 72, 72));
                g.fillRect(bookBaseX + u * 15, surfaceTopY - u * 4, u * 2, u * 3);
            }
        }

        if (bookCount >= 6) {
            int rBookX = midX + u * 24;
            int rBookMax = deskX + deskW - u * 31;
            if (rBookX + u * 17 <= rBookMax) {
                int rightCount = bookCount - 5;
                for (int rb = 0; rb < rightCount; rb = rb + 1) {
                    int cIdx = 5 + rb;
                    int rbx = rBookX + (rb % 2) * u;
                    int rbw = u * (18 - rb);
                    int rby = surfaceTopY + u - rb * (u * 5);
                    drawDeskBook(g, rbx, rby, rbw, u * 5, spineColors[cIdx], darkSpineColors[cIdx], u);
                }
            }
        }

        if (lampAnchorX > midX + u * 26) {
            g.setColor(PixelTheme.OUTLINE);
            g.fillRect(lampAnchorX + u * 1, surfaceTopY + u * 2, u * 11, u * 3);
            g.fillRect(lampAnchorX + u * 6, surfaceTopY - u * 12, u * 3, u * 14);
            g.fillRect(lampAnchorX + u * 2, surfaceTopY - u * 14, u * 7, u * 3);
            g.fillRect(lampAnchorX - u * 3, surfaceTopY - u * 17, u * 14, u * 6);

            g.setColor(new Color(224, 178, 68));
            g.fillRect(lampAnchorX + u * 2, surfaceTopY + u * 3, u * 9, u);
            g.fillRect(lampAnchorX + u * 7, surfaceTopY - u * 11, u, u * 13);
            g.fillRect(lampAnchorX + u * 3, surfaceTopY - u * 13, u * 5, u);

            g.setColor(new Color(54, 146, 86));
            g.fillRect(lampAnchorX - u * 2, surfaceTopY - u * 16, u * 12, u * 4);
            g.setColor(new Color(92, 186, 118));
            g.fillRect(lampAnchorX - u, surfaceTopY - u * 16, u * 10, u);
            g.setColor(new Color(255, 242, 148));
            g.fillRect(lampAnchorX - u, surfaceTopY - u * 12, u * 10, u);

            int mugX = lampAnchorX - u * 11;
            int mugY = surfaceTopY - u;
            g.setColor(PixelTheme.OUTLINE);
            g.fillRect(mugX, mugY, u * 7, u * 6);
            g.fillRect(mugX + u * 6, mugY + u, u * 3, u * 4);
            g.setColor(new Color(244, 232, 206));
            g.fillRect(mugX + u, mugY + u, u * 5, u * 4);
            g.fillRect(mugX + u * 7, mugY + u * 2, u, u * 2);
            g.setColor(new Color(148, 86, 48));
            g.fillRect(mugX + u, mugY + u, u * 5, u);

            if (!isResting) {
                int steamShift = (tick / 4) % 3;
                g.setColor(new Color(255, 255, 255, 180));
                g.fillRect(mugX + u * 2, mugY - u * 2 - steamShift * u, u, u * 2);
                g.fillRect(mugX + u * 4, mugY - u * 3 - ((steamShift + 1) % 3) * u, u, u * 2);
            }
        }
    }

    private static void drawDeskBook(Graphics2D g, int bx, int by, int bw, int bh,
            Color cover, Color darkCover, int u) {
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(bx, by, bw, bh);
        g.setColor(cover);
        g.fillRect(bx + u, by + u, bw - u * 2, u * 2);
        g.setColor(PixelTheme.PARCHMENT_LIGHT);
        g.fillRect(bx + u, by + u * 3, bw - u * 4, bh - u * 4);
        g.setColor(darkCover);
        g.fillRect(bx + bw - u * 3, by + u, u * 2, bh - u * 2);
    }

    private static void drawSchoolBackground(Graphics2D g, int ix, int iy, int iw, int ih,
            int floorY, int midX, double dayPhase, int tick, int u) {
        g.setColor(new Color(238, 224, 194));
        g.fillRect(ix, iy, iw, floorY - iy);
        g.setColor(new Color(206, 176, 132));
        g.fillRect(ix, floorY - u * 12, iw, u * 12);
        g.setColor(PixelTheme.WOOD_DARK);
        g.fillRect(ix, floorY - u * 12, iw, u * 2);

        g.setColor(new Color(188, 132, 78));
        g.fillRect(ix, floorY, iw, iy + ih - floorY);
        g.setColor(new Color(156, 102, 54));
        for (int fy = floorY + u * 7; fy < iy + ih; fy = fy + u * 7) {
            g.fillRect(ix, fy, iw, u);
        }

        int boardW = Math.min(u * 82, iw - u * 50);
        int boardH = u * 32;
        int boardX = midX - boardW / 2;
        int boardY = iy + u * 8;
        if (boardW > u * 36) {
            g.setColor(PixelTheme.OUTLINE);
            g.fillRect(boardX - u, boardY - u, boardW + u * 2, boardH + u * 2);
            g.setColor(PixelTheme.WOOD);
            g.fillRect(boardX, boardY, boardW, boardH);
            g.setColor(new Color(38, 86, 62));
            g.fillRect(boardX + u * 3, boardY + u * 3, boardW - u * 6, boardH - u * 6);

            g.setColor(new Color(196, 228, 206));
            g.fillRect(boardX + u * 7, boardY + u * 8, u * 14, u * 2);
            g.fillRect(boardX + boardW - u * 21, boardY + u * 8, u * 14, u * 2);

            g.setColor(Color.WHITE);
            g.fillRect(boardX + u * 9, boardY + boardH - u * 4, u * 6, u * 2);
            g.setColor(new Color(252, 212, 84));
            g.fillRect(boardX + u * 17, boardY + boardH - u * 4, u * 4, u * 2);
        }

        Color[] flagColors = {
            new Color(226, 72, 68), new Color(246, 198, 62),
            new Color(74, 152, 224), new Color(78, 178, 102)
        };
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(ix, iy + u * 2, iw, u);
        int flagIdx = 0;
        for (int fx = ix + u * 4; fx < ix + iw - u * 8; fx = fx + u * 11) {
            g.setColor(flagColors[flagIdx % flagColors.length]);
            g.fillRect(fx, iy + u * 3, u * 7, u * 3);
            g.fillRect(fx + u * 2, iy + u * 6, u * 3, u * 2);
            flagIdx = flagIdx + 1;
        }

        int clockSize = u * 18;
        int clockX = ix + u * 6;
        int clockY = iy + u * 10;
        if (clockX + clockSize < boardX - u * 3) {
            g.setColor(PixelTheme.OUTLINE);
            g.fillRect(clockX + u * 3, clockY, clockSize - u * 6, clockSize);
            g.fillRect(clockX + u, clockY + u * 2, clockSize - u * 2, clockSize - u * 4);
            g.fillRect(clockX, clockY + u * 3, clockSize, clockSize - u * 6);
            g.setColor(PixelTheme.WOOD);
            g.fillRect(clockX + u * 3, clockY + u, clockSize - u * 6, clockSize - u * 2);
            g.fillRect(clockX + u, clockY + u * 3, clockSize - u * 2, clockSize - u * 6);
            g.setColor(new Color(252, 248, 236));
            g.fillRect(clockX + u * 3, clockY + u * 3, clockSize - u * 6, clockSize - u * 6);
            int cx = clockX + clockSize / 2;
            int cy = clockY + clockSize / 2;
            g.setColor(PixelTheme.WOOD_DARK);
            g.fillRect(cx - u / 2, clockY + u * 3, u, u);
            g.fillRect(cx - u / 2, clockY + clockSize - u * 4, u, u);
            g.fillRect(clockX + u * 3, cy - u / 2, u, u);
            g.fillRect(clockX + clockSize - u * 4, cy - u / 2, u, u);
            g.setColor(PixelTheme.OUTLINE);
            g.fillRect(cx - u / 2, cy - u * 5, u, u * 5);
            g.fillRect(cx, cy - u / 2, u * 4, u);
        }

        int winX = boardX + boardW + u * 6;
        int winW = ix + iw - u * 6 - winX;
        if (winW >= u * 18) {
            int winY = iy + u * 10;
            int winH = u * 26;
            drawFramedWindow(g, winX, winY, winW, winH, floorY, u, false, false, dayPhase, tick);
            g.setColor(new Color(68, 152, 82));
            g.fillRect(winX, winY + winH - u * 8, winW, u * 8);
            g.fillRect(winX + u * 3, winY + winH - u * 12, winW - u * 6, u * 4);
        }

        int stageW = u * 92;
        int stageX = midX - stageW / 2;
        int stageY = floorY + u * 6;
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(stageX - u, stageY - u, stageW + u * 2, u * 15);
        g.setColor(PixelTheme.WOOD_LIGHT);
        g.fillRect(stageX, stageY, stageW, u * 9);
        g.setColor(PixelTheme.WOOD_DARK);
        g.fillRect(stageX, stageY + u * 9, stageW, u * 4);
        g.setColor(new Color(196, 52, 52));
        g.fillRect(stageX + u * 12, stageY + u * 2, stageW - u * 24, u * 7);
        g.setColor(new Color(246, 198, 72));
        g.fillRect(stageX + u * 12, stageY + u * 2, stageW - u * 24, u);

        drawPlanterBox(g, ix + u * 5, floorY - u * 6, u * 28, u);
        drawPlanterBox(g, ix + iw - u * 33, floorY - u * 6, u * 28, u);
    }

    private static void drawPlanterBox(Graphics2D g, int px, int py, int pw, int u) {
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(px - u, py, pw + u * 2, u * 12);
        g.setColor(new Color(148, 82, 46));
        g.fillRect(px, py + u * 4, pw, u * 7);
        g.setColor(new Color(188, 112, 68));
        g.fillRect(px - u, py + u * 2, pw + u * 2, u * 3);
        g.setColor(new Color(44, 118, 56));
        g.fillRect(px + u, py - u * 4, pw - u * 2, u * 6);
        g.setColor(new Color(74, 166, 82));
        g.fillRect(px, py - u * 6, pw, u * 6);
        g.setColor(new Color(118, 206, 108));
        g.fillRect(px + u * 3, py - u * 8, pw - u * 6, u * 3);
        drawTinyFlower(g, px + u * 4, py - u * 5, new Color(242, 82, 82), u);
        drawTinyFlower(g, px + pw / 2 - u * 2, py - u * 7, new Color(255, 218, 78), u);
        drawTinyFlower(g, px + pw - u * 8, py - u * 5, new Color(252, 148, 174), u);
    }

    private static void drawTinyFlower(Graphics2D g, int fx, int fy, Color petal, int u) {
        g.setColor(petal);
        g.fillRect(fx + u, fy, u * 2, u * 4);
        g.fillRect(fx, fy + u, u * 4, u * 2);
        g.setColor(Color.WHITE);
        g.fillRect(fx + u, fy + u, u * 2, u * 2);
    }

    private static void drawOfficeBackground(Graphics2D g, int ix, int iy, int iw, int ih,
            int floorY, int midX, int cashLevel, double dayPhase, int tick, int u) {
        g.setColor(new Color(214, 222, 234));
        g.fillRect(ix, iy, iw, floorY - iy);
        g.setColor(new Color(142, 152, 168));
        g.fillRect(ix, floorY - u * 3, iw, u * 3);

        g.setColor(new Color(108, 122, 144));
        g.fillRect(ix, floorY, iw, iy + ih - floorY);
        g.setColor(new Color(94, 108, 130));
        for (int tx = ix; tx < ix + iw; tx = tx + u * 16) {
            g.fillRect(tx, floorY, u, iy + ih - floorY);
        }

        double nightFactor = computeNightFactor(dayPhase);
        int winX = ix + u * 10;
        int winY = iy + u * 6;
        int winW = iw - u * 20;
        int winH = floorY - winY - u * 5;
        if (winW > u * 40 && winH > u * 20) {
            g.setColor(PixelTheme.OUTLINE);
            g.fillRect(winX - u, winY - u, winW + u * 2, winH + u * 2);

            drawDynamicSky(g, winX, winY, winW, winH, dayPhase, tick, u, true);

            g.setColor(new Color(86, 112, 144));
            g.fillRect(winX + u * 4, winY + u * 14, u * 16, winH - u * 14);
            g.fillRect(winX + winW / 2 - u * 12, winY + u * 10, u * 22, winH - u * 10);
            g.fillRect(winX + winW - u * 24, winY + u * 12, u * 18, winH - u * 12);

            int[] bWidths = {16, 20, 14, 22, 16, 18};
            int[] bHeights = {28, 36, 22, 40, 26, 34};
            Color[] bColors = {
                new Color(62, 80, 108),
                new Color(78, 98, 128),
                new Color(52, 68, 92)
            };
            int litAlpha = 115 + (int) (nightFactor * 140.0);
            if (litAlpha > 255) {
                litAlpha = 255;
            }
            int curX = winX + u * 2;
            int idx = 0;
            while (curX < winX + winW - u * 6) {
                int bw = bWidths[idx % bWidths.length] * u;
                int bh = Math.min(winH - u * 4, bHeights[idx % bHeights.length] * u);
                if (curX + bw > winX + winW - u * 2) {
                    bw = winX + winW - u * 2 - curX;
                }
                if (bw >= u * 8) {
                    int by = winY + winH - bh;
                    g.setColor(bColors[idx % bColors.length]);
                    g.fillRect(curX, by, bw, bh);

                    g.setColor(new Color(255, 232, 136, litAlpha));
                    for (int wy = by + u * 3; wy < winY + winH - u * 3; wy = wy + u * 5) {
                        for (int wx = curX + u * 2; wx < curX + bw - u * 3; wx = wx + u * 5) {
                            if (((wx + wy) / u) % 2 == 0) {
                                g.fillRect(wx, wy, u * 3, u * 3);
                            }
                        }
                    }
                }
                curX = curX + bw + u * 2;
                idx = idx + 1;
            }

            g.setColor(new Color(54, 62, 76));
            g.fillRect(winX + winW / 3, winY, u * 2, winH);
            g.fillRect(winX + (winW * 2) / 3, winY, u * 2, winH);
        }

        int matW = u * 82;
        int matX = midX - matW / 2;
        int matY = floorY + u * 8;
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(matX - u, matY - u, matW + u * 2, u * 13);
        g.setColor(new Color(62, 76, 102));
        g.fillRect(matX, matY, matW, u * 11);
        g.setColor(new Color(224, 178, 72));
        g.fillRect(matX + u * 2, matY + u * 2, matW - u * 4, u);
        g.fillRect(matX + u * 2, matY + u * 8, matW - u * 4, u);

        BufferedImage officePlant = PixelSprites.getOfficePlant();
        int opw = officePlant.getWidth() * u;
        int oph = officePlant.getHeight() * u;
        int potX = ix + iw - opw - u * 8;
        int potY = floorY + u * 6 - oph;
        if (potX > midX + u * 28) {
            g.drawImage(officePlant, potX, potY, opw, oph, null);
        }

        if (cashLevel >= 1) {
            drawCashStacks(g, ix, iw, floorY, midX, cashLevel, tick, u);
        }
    }

    private static void drawCashStacks(Graphics2D g, int ix, int iw, int floorY, int midX,
            int cashLevel, int tick, int u) {
        BufferedImage stack = PixelSprites.getCashStack();
        int sw = stack.getWidth() * u;
        int sh = stack.getHeight() * u;
        int leftMaxX = midX - u * 42;
        int baseX = ix + u * 4;
        int baseY = floorY + u * 9;
        int stepY = u * 5;
        if (baseX + sw > leftMaxX) {
            leftMaxX = midX - u * 26;
        }
        if (baseX + sw > leftMaxX) {
            return;
        }

        drawCashColumn(g, stack, baseX, baseY, 2, stepY, sw, sh);
        if (baseX + u * 17 + sw <= leftMaxX) {
            drawCashColumn(g, stack, baseX + u * 17, baseY + u * 2, 2, stepY, sw, sh);
        }

        if (cashLevel >= 2) {
            drawCashColumn(g, stack, baseX, baseY - stepY * 2, 1, stepY, sw, sh);
            if (baseX + u * 17 + sw <= leftMaxX) {
                drawCashColumn(g, stack, baseX + u * 17, baseY + u * 2 - stepY * 2, 1, stepY, sw, sh);
            }
            if (baseX + u * 34 + sw <= leftMaxX) {
                drawCashColumn(g, stack, baseX + u * 34, baseY + u * 4, 2, stepY, sw, sh);
            }
            int rightBaseX = Math.max(midX + u * 43, ix + iw - sw - u * 5);
            if (rightBaseX + sw <= ix + iw - u * 2) {
                drawCashColumn(g, stack, rightBaseX, baseY + u * 3, 2, stepY, sw, sh);
            }
        }

        if (cashLevel >= 3) {
            drawCashColumn(g, stack, baseX, baseY - stepY * 3, 1, stepY, sw, sh);
            if (baseX + u * 17 + sw <= leftMaxX) {
                drawCashColumn(g, stack, baseX + u * 17, baseY + u * 2 - stepY * 3, 1, stepY, sw, sh);
            }
            if (baseX + u * 34 + sw <= leftMaxX) {
                drawCashColumn(g, stack, baseX + u * 34, baseY + u * 4 - stepY * 2, 1, stepY, sw, sh);
            }
            drawCashColumn(g, stack, baseX + u * 9, baseY - stepY * 4 + u, 1, stepY, sw, sh);

            int rightCol1 = midX + u * 43;
            int rightCol2 = rightCol1 + u * 17;
            if (rightCol1 + sw <= ix + iw - u * 2) {
                drawCashColumn(g, stack, rightCol1, baseY + u * 4, 2, stepY, sw, sh);
            }
            if (rightCol2 + sw <= ix + iw - u * 2) {
                drawCashColumn(g, stack, rightCol2, baseY + u * 3 - stepY * 2, 2, stepY, sw, sh);
            }
        }

        if ((tick / 6) % 2 == 0) {
            g.setColor(Color.WHITE);
            g.fillRect(baseX + u * 10, baseY - stepY * 2 + u * 2, u * 2, u * 2);
        }
    }

    private static void drawCashColumn(Graphics2D g, BufferedImage stack, int x, int bottomY,
            int count, int stepY, int sw, int sh) {
        for (int i = 0; i < count; i = i + 1) {
            g.drawImage(stack, x, bottomY - i * stepY, sw, sh, null);
        }
    }

    private static void drawResortBackground(Graphics2D g, int ix, int iy, int iw, int ih,
            int floorY, int midX, int goldBarCount, boolean showSupercar,
            boolean isResting, double dayPhase, int tick, int u) {
        int seaY = iy + (int) (ih * 0.36);
        int beachY = floorY - u * 4;

        // 열린 해변 하늘 전체를 아침->정오->노을->밤 사이클로 부드럽게 렌더링
        drawDynamicSky(g, ix, iy, iw, seaY - iy + 1, dayPhase, tick, u, true);

        g.setColor(new Color(72, 164, 134));
        g.fillRect(midX + u * 16, seaY - u * 3, u * 20, u * 3);
        g.fillRect(midX + u * 20, seaY - u * 5, u * 12, u * 2);

        Color seaDeep = sampleCycleColor(dayPhase,
                new Color(28, 124, 168), new Color(20, 132, 178),
                new Color(74, 72, 118), new Color(16, 44, 82));
        Color seaShallow = sampleCycleColor(dayPhase,
                new Color(48, 178, 192), new Color(34, 188, 196),
                new Color(116, 108, 148), new Color(24, 68, 112));
        Color foam = sampleCycleColor(dayPhase,
                new Color(236, 246, 255), new Color(224, 252, 255),
                new Color(246, 206, 186), new Color(142, 176, 212));

        g.setColor(seaDeep);
        g.fillRect(ix, seaY, iw, u * 5);
        g.setColor(seaShallow);
        g.fillRect(ix, seaY + u * 5, iw, beachY - seaY - u * 5);

        int waveStep = (tick / 5) % 4;
        g.setColor(foam);
        for (int wx = ix + waveStep * u * 3; wx < ix + iw - u * 12; wx = wx + u * 26) {
            g.fillRect(wx, seaY + u * 10, u * 10, u * 2);
            g.fillRect(wx + u * 8, beachY - u * 6, u * 12, u * 2);
        }
        g.fillRect(ix, beachY - u * 2, iw, u * 3);

        Color sand = sampleCycleColor(dayPhase,
                new Color(238, 206, 142), new Color(242, 212, 144),
                new Color(228, 178, 126), new Color(176, 154, 118));
        Color sandSpec = sampleCycleColor(dayPhase,
                new Color(218, 182, 112), new Color(226, 188, 114),
                new Color(204, 152, 102), new Color(150, 128, 96));

        g.setColor(sand);
        g.fillRect(ix, beachY, iw, iy + ih - beachY);
        g.setColor(sandSpec);
        for (int sx = ix + u * 8; sx < ix + iw - u * 10; sx = sx + u * 22) {
            g.fillRect(sx, beachY + u * 8, u * 5, u * 2);
            g.fillRect(sx + u * 10, beachY + u * 17, u * 6, u * 2);
        }

        g.setColor(new Color(242, 114, 102));
        g.fillRect(midX - u * 18, beachY + u * 15, u * 4, u * 2);
        g.fillRect(midX - u * 17, beachY + u * 14, u * 2, u * 4);
        g.setColor(new Color(255, 244, 224));
        g.fillRect(midX + u * 18, beachY + u * 5, u * 4, u * 3);

        drawPalmTree(g, ix + u * 2, beachY + u * 9, u);

        int[] sunbedRect = computeSunbedRect(ix, iw, beachY, midX, u);
        if (sunbedRect != null) {
            BufferedImage sunbedImg;
            if (isResting) {
                sunbedImg = PixelSprites.getSunbedRooster();
            } else {
                sunbedImg = PixelSprites.getSunbedEmpty();
            }
            g.setColor(new Color(148, 118, 66, 120));
            g.fillRect(sunbedRect[0] + u * 8, sunbedRect[1] + sunbedRect[3] - u * 2,
                    sunbedRect[2] - u * 12, u * 2);
            g.drawImage(sunbedImg, sunbedRect[0], sunbedRect[1],
                    sunbedRect[2], sunbedRect[3], null);
        }

        if (showSupercar) {
            drawSupercar(g, ix, iw, beachY, midX, u);
        }

        if (goldBarCount > 0) {
            drawBoundedGoldPile(g, ix, iw, iy, ih, beachY, midX, goldBarCount, tick, u);
        }
    }

    /**
     * 휴양지 해변 왼쪽 중단에 배치되는 선베드(비치 체어)의 {x, y, w, h} 좌표를 반환한다.
     */
    public static int[] computeSunbedRect(int ix, int iw, int beachY, int midX, int u) {
        BufferedImage bed = PixelSprites.getSunbedEmpty();
        int drawW = bed.getWidth() * u;
        int drawH = bed.getHeight() * u;
        int drawX = midX - u * 56;
        if (drawX < ix + u * 2) {
            drawX = ix + u * 2;
        }
        int drawY = beachY + u * 5 - drawH;
        return new int[] {drawX, drawY, drawW, drawH};
    }

    private static void drawPixelCloud(Graphics2D g, int cx, int cy, int u,
            Color cloudColor, Color skyTop) {
        Color shadow = lerpColor(cloudColor, skyTop, 0.35);
        g.setColor(shadow);
        g.fillRect(cx + u * 2, cy + u * 5, u * 20, u * 2);
        g.setColor(cloudColor);
        g.fillRect(cx, cy + u * 2, u * 22, u * 4);
        g.fillRect(cx + u * 4, cy, u * 12, u * 2);
        g.fillRect(cx + u * 13, cy + u, u * 6, u * 2);
    }

    private static void drawPalmTree(Graphics2D g, int trunkX, int groundY, int u) {
        BufferedImage palm = PixelSprites.getPalmTree();
        int pw = palm.getWidth() * u;
        int ph = palm.getHeight() * u;
        g.drawImage(palm, trunkX, groundY - ph, pw, ph, null);
    }

    private static void drawBoundedGoldPile(Graphics2D g, int ix, int iw, int iy, int ih,
            int beachY, int midX, int count, int tick, int u) {
        BufferedImage ingot = PixelSprites.getGoldIngot();
        int bw = ingot.getWidth() * u;
        int bh = ingot.getHeight() * u;

        int charClear = u * 23;
        if (u == 1) {
            charClear = 34;
        }
        int leftMinX = ix + u * 2;
        int leftMaxX = midX - charClear;
        int rightMinX = midX + charClear;
        int rightMaxX = ix + iw - u * 2;

        int leftBaseY = iy + ih - bh - u * 3;
        int rightBaseY = iy + ih - bh - u * 2;
        int minTopY = beachY - u * 4;

        int limit = count;
        if (limit > GOLD_SLOTS.length) {
            limit = GOLD_SLOTS.length;
        }

        for (int row = 0; row <= 6; row = row + 1) {
            for (int idx = 0; idx < limit; idx = idx + 1) {
                int[] slot = GOLD_SLOTS[idx];
                if (slot[2] == row) {
                    int side = slot[0];
                    int xPos;
                    int yPos;
                    int boundLeft;
                    int boundRight;
                    if (side == 0) {
                        xPos = leftMinX + slot[1] * u;
                        yPos = leftBaseY - row * (u * 5);
                        boundLeft = leftMinX;
                        boundRight = leftMaxX;
                    } else {
                        xPos = rightMinX + slot[1] * u;
                        yPos = rightBaseY - row * (u * 5);
                        boundLeft = rightMinX;
                        boundRight = rightMaxX;
                    }

                    boolean inHoriz = xPos >= boundLeft && xPos + bw <= boundRight;
                    boolean inVert = yPos >= minTopY && yPos + bh <= iy + ih - u;
                    if (inHoriz && inVert) {
                        g.drawImage(ingot, xPos, yPos, bw, bh, null);
                        if ((tick / 4 + idx) % 9 == 0) {
                            g.setColor(Color.WHITE);
                            int spX = xPos + u * 3;
                            int spY = yPos + u * 1;
                            g.fillRect(spX - u, spY, u * 3, u);
                            g.fillRect(spX, spY - u, u, u * 3);
                        }
                    }
                }
            }
        }
    }

    /**
     * 휴양지 해변에 주차될 슈퍼카의 정확한 위치와 크기 {drawX, drawY, drawW, drawH}를 반환한다.
     */
    public static int[] computeSupercarRect(int ix, int iw, int beachY, int midX, int u) {
        BufferedImage car = PixelSprites.getSupercar();
        int leftBound = midX + u * 26;
        int rightBound = ix + iw - u * 3;
        int availW = rightBound - leftBound;
        if (availW < 48) {
            return null;
        }

        int drawW = car.getWidth() * u;
        int drawH = car.getHeight() * u;
        if (drawW > availW) {
            drawW = availW;
            drawH = (car.getHeight() * availW) / car.getWidth();
        }
        int drawX = rightBound - drawW;
        int drawY = beachY + u * 8 - drawH;
        return new int[] {drawX, drawY, drawW, drawH};
    }

    private static void drawSupercar(Graphics2D g, int ix, int iw, int beachY, int midX, int u) {
        int[] rect = computeSupercarRect(ix, iw, beachY, midX, u);
        if (rect == null) {
            return;
        }
        BufferedImage car = PixelSprites.getSupercar();
        int drawX = rect[0];
        int drawY = rect[1];
        int drawW = rect[2];
        int drawH = rect[3];

        g.setColor(new Color(148, 118, 66, 120));
        g.fillRect(drawX + u * 3, drawY + drawH - u * 3, drawW - u * 6, u * 2);

        g.drawImage(car, drawX, drawY, drawW, drawH, null);
    }

    /**
     * 챕터 간 교통수단 이동 컷씬(버스, 지하철, 해안도로 슈퍼카)을 내부 프레임 영역에 그린다.
     */
    public static void drawTravelCutscene(Graphics2D g, int ix, int iy, int iw, int ih,
            int transitionType, double progress, double dayPhase, int tick, int u) {
        double p = progress;
        if (p < 0.0) {
            p = 0.0;
        }
        if (p > 1.0) {
            p = 1.0;
        }
        if (transitionType == SceneTransition.TYPE_BUS) {
            drawBusCutscene(g, ix, iy, iw, ih, p, dayPhase, tick, u);
        } else if (transitionType == SceneTransition.TYPE_SUBWAY) {
            drawSubwayCutscene(g, ix, iy, iw, ih, p, tick, u);
        } else if (transitionType == SceneTransition.TYPE_SUPERCAR) {
            drawSupercarCutscene(g, ix, iy, iw, ih, p, dayPhase, tick, u);
        }
    }

    private static void drawBusCutscene(Graphics2D g, int ix, int iy, int iw, int ih,
            double progress, double dayPhase, int tick, int u) {
        int roadY = iy + (int) (ih * 0.64);
        drawDynamicSky(g, ix, iy, iw, roadY - iy + 1, dayPhase, tick, u, true);

        // 뒤로 흐르는 도심 지붕/나무 실루엣
        int scroll = (int) Math.round(progress * (double) (iw + u * 60));
        int townStep = u * 44;
        Color buildingCol = sampleCycleColor(dayPhase,
                new Color(162, 168, 192), new Color(152, 174, 202),
                new Color(138, 108, 134), new Color(46, 56, 86));
        for (int i = -1; i < (iw / townStep) + 3; i = i + 1) {
            int bx = ix + i * townStep - (scroll % townStep);
            int bh = u * (16 + ((i * 7 + 3) % 14));
            g.setColor(buildingCol);
            g.fillRect(bx, roadY - u * 4 - bh, u * 30, bh);
        }

        int treeStep = u * 36;
        for (int i = -1; i < (iw / treeStep) + 3; i = i + 1) {
            int tx = ix + i * treeStep - ((scroll * 3 / 2) % treeStep);
            g.setColor(new Color(102, 64, 38));
            g.fillRect(tx + u * 5, roadY - u * 10, u * 4, u * 7);
            g.setColor(new Color(62, 148, 72));
            g.fillRect(tx + u * 1, roadY - u * 18, u * 12, u * 9);
            g.setColor(new Color(98, 188, 96));
            g.fillRect(tx + u * 3, roadY - u * 21, u * 8, u * 5);
        }

        // 버스 정류장 표지판
        int signX = ix + (int) ((double) iw * 0.78) - scroll;
        if (signX + u * 8 >= ix && signX <= ix + iw) {
            g.setColor(PixelTheme.OUTLINE);
            g.fillRect(signX + u * 3, roadY - u * 22, u * 2, u * 19);
            g.fillRect(signX, roadY - u * 26, u * 8, u * 7);
            g.setColor(new Color(74, 152, 224));
            g.fillRect(signX + u, roadY - u * 25, u * 6, u * 5);
        }

        // 인도 연석과 아스팔트 도로
        g.setColor(new Color(188, 182, 172));
        g.fillRect(ix, roadY - u * 4, iw, u * 4);
        g.setColor(new Color(128, 124, 118));
        g.fillRect(ix, roadY, iw, u);

        g.setColor(new Color(66, 70, 82));
        g.fillRect(ix, roadY + u, iw, iy + ih - (roadY + u));

        // 도로 중앙 노란 점선
        int dashStep = u * 24;
        int dashScroll = (scroll * 2) % dashStep;
        int dashY = roadY + (iy + ih - roadY) / 2;
        g.setColor(new Color(246, 206, 86));
        for (int dx = ix - dashScroll; dx < ix + iw; dx = dx + dashStep) {
            g.fillRect(dx, dashY, u * 12, u * 2);
        }

        // 버스 주행 (좌 -> 우)
        BufferedImage bus = PixelSprites.getBusSprite();
        int scale = u + 1;
        int busW = bus.getWidth() * scale;
        int busH = bus.getHeight() * scale;
        int startX = ix - busW + u * 12;
        int endX = ix + iw - u * 10;
        int busX = startX + (int) Math.round(progress * (double) (endX - startX));
        int bobY = 0;
        if (tick % 2 == 1) {
            bobY = -u;
        }
        int busY = roadY + u * 16 - busH + bobY;

        g.setColor(new Color(34, 38, 46, 120));
        g.fillRect(busX + u * 4, roadY + u * 14, busW - u * 8, u * 3);

        double nightFactor = computeNightFactor(dayPhase);
        if (nightFactor > 0.25) {
            int beamA = (int) (nightFactor * 85.0);
            g.setColor(new Color(255, 240, 152, beamA));
            g.fillRect(busX + busW - u * 2, busY + scale * 12, u * 18, scale * 5);
            g.fillRect(busX + busW + u * 14, busY + scale * 11, u * 16, scale * 7);
        }

        g.drawImage(bus, busX, busY, busW, busH, null);

        // 배기구 도트 연기
        for (int p = 0; p < 3; p = p + 1) {
            int puffOff = ((tick * 3 + p * 7) % 16) * u;
            int px = busX - u * 3 - puffOff;
            int py = roadY + u * 10 - (p % 2) * u * 3;
            int pSize = Math.max(u * 2, u * (4 - p));
            g.setColor(new Color(238, 234, 224, 175 - p * 45));
            g.fillRect(px, py, pSize, pSize);
        }
    }

    private static void drawSubwayCutscene(Graphics2D g, int ix, int iy, int iw, int ih,
            double progress, int tick, int u) {
        int trackY = iy + (int) (ih * 0.72);

        // 지하철 터널 어두운 타일 벽면
        g.setColor(new Color(34, 42, 56));
        g.fillRect(ix, iy, iw, trackY - iy);
        g.setColor(new Color(44, 54, 70));
        for (int ty = iy + u * 12; ty < trackY; ty = ty + u * 10) {
            g.fillRect(ix, ty, iw, u);
        }

        // 빠르게 스쳐가는 콘크리트 기둥 및 천장 형광등
        int scroll = (int) Math.round(progress * (double) (iw * 3));
        int pillarStep = u * 52;
        int pillarShift = scroll % pillarStep;
        for (int i = -1; i < (iw / pillarStep) + 3; i = i + 1) {
            int px = ix + i * pillarStep - pillarShift;
            g.setColor(new Color(24, 30, 42));
            g.fillRect(px, iy, u * 10, trackY - iy);
            g.setColor(new Color(54, 66, 84));
            g.fillRect(px + u * 2, iy, u * 2, trackY - iy);

            // 천장 형광등
            int lx = px + pillarStep / 2 - u * 6;
            g.setColor(new Color(224, 242, 255));
            g.fillRect(lx, iy + u * 3, u * 14, u * 3);
            g.setColor(new Color(180, 224, 255, 32));
            g.fillRect(lx - u * 2, iy + u * 6, u * 18, u * 12);
        }

        // 속도감 가로 라인
        g.setColor(new Color(110, 140, 180, 70));
        for (int sy = 0; sy < 3; sy = sy + 1) {
            int lineX = ix + ((scroll * 2 + sy * u * 45) % Math.max(u * 10, iw - u * 20));
            int lineY = iy + u * 16 + sy * u * 14;
            g.fillRect(iw + ix - (lineX - ix) - u * 24, lineY, u * 22, u);
        }

        // 선로 자갈 바닥 및 레일/침목
        g.setColor(new Color(40, 36, 38));
        g.fillRect(ix, trackY, iw, iy + ih - trackY);
        int tieStep = u * 14;
        int tieShift = (scroll * 2) % tieStep;
        g.setColor(new Color(82, 62, 48));
        for (int tx = ix - tieShift; tx < ix + iw; tx = tx + tieStep) {
            g.fillRect(tx, trackY + u * 3, u * 6, u * 8);
        }
        g.setColor(new Color(164, 174, 190));
        g.fillRect(ix, trackY + u * 4, iw, u * 2);
        g.fillRect(ix, trackY + u * 9, iw, u * 2);

        // 지하철 전동차 (좌 -> 우)
        BufferedImage train = PixelSprites.getSubwaySprite();
        int scale = u + 1;
        int trainW = train.getWidth() * scale;
        int trainH = train.getHeight() * scale;
        int startX = ix - trainW + u * 16;
        int endX = ix + iw - u * 12;
        int trainX = startX + (int) Math.round(progress * (double) (endX - startX));
        int trainY = trackY + u * 5 - trainH;

        // 앞 헤드라이트 빔 + 창문 빛 반사
        g.setColor(new Color(255, 246, 172, 95));
        g.fillRect(trainX + trainW - u * 4, trainY + scale * 11, u * 24, scale * 6);
        g.setColor(new Color(255, 232, 138, 42));
        g.fillRect(trainX + scale * 6, trackY + u * 5, trainW - scale * 14, u * 5);

        g.drawImage(train, trainX, trainY, trainW, trainH, null);
    }

    private static void drawSupercarCutscene(Graphics2D g, int ix, int iy, int iw, int ih,
            double progress, double dayPhase, int tick, int u) {
        int seaY = iy + (int) (ih * 0.36);
        int roadTopY = iy + (int) (ih * 0.56);
        drawDynamicSky(g, ix, iy, iw, seaY - iy + 1, dayPhase, tick, u, true);

        Color seaCol = sampleCycleColor(dayPhase,
                new Color(38, 162, 186), new Color(28, 174, 192),
                new Color(102, 94, 142), new Color(20, 56, 98));
        g.setColor(seaCol);
        g.fillRect(ix, seaY, iw, roadTopY - seaY);

        int scroll = (int) Math.round(progress * (double) (iw * 3));
        Color foam = sampleCycleColor(dayPhase,
                new Color(236, 246, 255), new Color(224, 252, 255),
                new Color(246, 206, 186), new Color(142, 176, 212));
        g.setColor(foam);
        int waveStep = u * 28;
        int waveShift = (scroll / 2) % waveStep;
        for (int wx = ix - waveShift; wx < ix + iw; wx = wx + waveStep) {
            g.fillRect(wx, seaY + u * 5, u * 12, u * 2);
        }

        // 스쳐 지나가는 야자수 실루엣
        int palmStep = u * 64;
        int palmShift = scroll % palmStep;
        for (int i = -1; i < (iw / palmStep) + 3; i = i + 1) {
            int px = ix + i * palmStep - palmShift;
            g.setColor(new Color(124, 76, 38));
            g.fillRect(px + u * 6, roadTopY - u * 20, u * 3, u * 18);
            g.setColor(new Color(52, 148, 72));
            g.fillRect(px, roadTopY - u * 24, u * 16, u * 5);
            g.fillRect(px + u * 3, roadTopY - u * 27, u * 10, u * 4);
        }

        // 해안가 가드레일 + 도로
        g.setColor(new Color(214, 200, 168));
        g.fillRect(ix, roadTopY - u * 3, iw, u * 3);
        g.setColor(new Color(232, 236, 242));
        g.fillRect(ix, roadTopY - u * 4, iw, u * 2);
        int postStep = u * 20;
        int postShift = (scroll * 2) % postStep;
        for (int rx = ix - postShift; rx < ix + iw; rx = rx + postStep) {
            g.setColor(new Color(144, 152, 166));
            g.fillRect(rx, roadTopY - u * 4, u * 2, u * 4);
        }

        g.setColor(new Color(62, 66, 78));
        g.fillRect(ix, roadTopY, iw, iy + ih - roadTopY);

        int laneY = roadTopY + (iy + ih - roadTopY) / 2;
        int laneStep = u * 26;
        int laneShift = (scroll * 3) % laneStep;
        g.setColor(new Color(246, 248, 252));
        for (int lx = ix - laneShift; lx < ix + iw; lx = lx + laneStep) {
            g.fillRect(lx, laneY, u * 14, u * 2);
        }

        // 슈퍼카 질주 (좌 -> 우)
        BufferedImage car = PixelSprites.getSupercar();
        int scale = u + 1;
        int carW = car.getWidth() * scale;
        int carH = car.getHeight() * scale;
        int startX = ix - carW + u * 10;
        int endX = ix + iw - u * 8;
        int carX = startX + (int) Math.round(progress * (double) (endX - startX));
        int carY = roadTopY + u * 22 - carH;

        g.setColor(new Color(28, 30, 38, 125));
        g.fillRect(carX + scale * 4, carY + carH - scale * 2, carW - scale * 8, scale * 2);

        double nightFactor = computeNightFactor(dayPhase);
        if (nightFactor > 0.25) {
            int beamA = (int) (nightFactor * 105.0);
            g.setColor(new Color(255, 242, 148, beamA));
            g.fillRect(carX + carW - scale * 2, carY + scale * 8, u * 22, scale * 4);
        }

        g.drawImage(car, carX, carY, carW, carH, null);

        // 차창 안 작은 선글라스 닭 운전수
        g.setColor(new Color(255, 252, 245));
        g.fillRect(carX + scale * 20, carY + scale * 4, scale * 4, scale * 2);
        g.setColor(new Color(224, 56, 56));
        g.fillRect(carX + scale * 21, carY + scale * 3, scale * 2, scale);
        g.setColor(new Color(34, 34, 42));
        g.fillRect(carX + scale * 21, carY + scale * 4, scale * 3, scale);

        // 배기 바람 선
        g.setColor(new Color(238, 242, 248, 170));
        for (int s = 0; s < 3; s = s + 1) {
            int sw = u * (8 + ((tick + s * 3) % 8));
            int sx = carX - u * 3 - sw - s * u * 4;
            int sy = carY + carH - scale * (4 + s * 3);
            g.fillRect(sx, sy, sw, u);
        }
    }

    private static void drawRestOverlay(Graphics2D g, int ix, int iy, int iw, int ih,
            int floorY, int midX, int lifeStage, double dayPhase, int tick, int u, String restBadgeText) {
        double nightFactor = computeNightFactor(dayPhase);

        if (lifeStage >= 8 && lifeStage <= 14) {
            // 180~300분(학교·회사): 자지 않고 웃는 얼굴 옆에 픽셀 음표(♪)를 띄우며 여유롭게 휴식
            int notePhase = tick % 12;
            int baseNy1 = iy + (int) (ih * 0.44);
            int baseNy2 = iy + (int) (ih * 0.36);
            drawPixelNote(g, midX + u * 23, baseNy1 - (notePhase * u) / 2, u, new Color(255, 224, 96));
            drawPixelNote(g, midX + u * 33, baseNy2 - (((notePhase + 5) % 12) * u) / 2, u, new Color(142, 234, 220));
        } else {
            // 0~180분(방/책상) 및 300~720분(휴양지 선베드): 은은한 휴식 틴트와 'Z z' 낮잠 연출
            int restAlpha = (int) (24.0 - nightFactor * 12.0);
            if (restAlpha > 0) {
                g.setColor(new Color(20, 32, 66, restAlpha));
                g.fillRect(ix, iy, iw, ih);
            }

            int zPhase = tick % 12;
            int zx1 = midX + u * 24;
            int zx2 = midX + u * 32;
            int baseZy1 = iy + (int) (ih * 0.48);
            int baseZy2 = iy + (int) (ih * 0.40);
            if (lifeStage >= 4 && lifeStage <= 7) {
                baseZy1 = floorY - u * 20;
                baseZy2 = floorY - u * 28;
            } else if (lifeStage >= 15) {
                int[] bedRect = computeSunbedRect(ix, iw, floorY - u * 4, midX, u);
                if (bedRect != null) {
                    zx1 = bedRect[0] + u * 12;
                    zx2 = bedRect[0] + u * 21;
                    baseZy1 = bedRect[1] - u * 3;
                    baseZy2 = bedRect[1] - u * 10;
                }
            }
            drawPixelZ(g, zx1, baseZy1 - (zPhase * u) / 2, u, new Color(255, 250, 210));
            drawPixelZ(g, zx2, baseZy2 - (((zPhase + 4) % 12) * u) / 2, u, new Color(196, 238, 255));
        }

        String badge = "휴식 중";
        if (restBadgeText != null && restBadgeText.length() > 0) {
            badge = restBadgeText;
        }
        int fontSize = 11;
        if (u >= 2) {
            fontSize = 12;
        }
        g.setFont(PixelTheme.getPixelFont(Font.BOLD, fontSize));
        FontMetrics fm = g.getFontMetrics();
        int padX = u * 4;
        int padY = u * 2;
        int bw = fm.stringWidth(badge) + padX * 2;
        int bh = fm.getHeight() + padY * 2;
        int bx = ix + iw - bw - u * 4;
        int by = iy + u * 4;

        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(bx, by, bw, bh);
        g.setColor(new Color(74, 186, 168));
        g.fillRect(bx + u, by + u, bw - u * 2, bh - u * 2);
        g.setColor(Color.WHITE);
        g.drawString(badge, bx + padX, by + padY + fm.getAscent());
    }

    private static void drawPixelNote(Graphics2D g, int x, int y, int u, Color color) {
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(x + u, y - u, u * 4, u * 3);
        g.fillRect(x + u, y + u * 2, u * 3, u * 2);
        g.fillRect(x - u, y + u * 3, u * 5, u * 4);
        g.setColor(color);
        g.fillRect(x + u * 2, y, u, u * 5);
        g.fillRect(x + u * 3, y + u, u, u);
        g.fillRect(x, y + u * 4, u * 3, u * 2);
    }

    private static void drawPixelZ(Graphics2D g, int x, int y, int u, Color color) {
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(x - u, y - u, u * 6, u * 7);
        g.setColor(color);
        g.fillRect(x, y, u * 4, u);
        g.fillRect(x + u * 2, y + u, u * 2, u);
        g.fillRect(x + u, y + u * 2, u * 2, u);
        g.fillRect(x, y + u * 3, u * 2, u);
        g.fillRect(x, y + u * 4, u * 4, u);
    }
}
