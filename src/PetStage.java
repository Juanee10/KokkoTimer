import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * 0분~12시간 타임라인에 맞춰 알, 노란 병아리, 흰 병아리, 성체 닭 캐릭터를
 * 챕터별 바닥·책상 깊이와 자연스러운 낮잠 자세(다리 감춤 / 책상 엎드림)로 그리는 클래스
 */
public abstract class PetStage {

    public void draw(Graphics2D g, int w, int h, TimerData data, int tick) {
        drawCharacter(g, w, h, data, tick);
        drawBubble(g, w, h, data, tick);
    }

    public abstract void drawCharacter(Graphics2D g, int w, int h, TimerData data, int tick);

    public abstract void drawBubble(Graphics2D g, int w, int h, TimerData data, int tick);

    protected int computeSceneUnit(int w, int h) {
        if (w < 320 || h < 200) {
            return 1;
        }
        return 2;
    }

    protected int computeCharUnit(int w, int h) {
        if (w < 320 || h < 200) {
            return 2;
        }
        return 3;
    }

    protected int computeFloorY(int h, int sceneUnit) {
        int iy = sceneUnit * 3;
        int ih = h - sceneUnit * 6;
        return iy + (int) (ih * 0.67);
    }

    protected void drawSpeechBubble(Graphics2D g, String text, int cx, int targetTopY,
            int canvasW, int sceneUnit) {
        if (text == null || text.length() == 0) {
            return;
        }

        int fontSize = 11;
        if (sceneUnit >= 2) {
            fontSize = 13;
        }
        Font font = PixelTheme.getPixelFont(Font.BOLD, fontSize);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();

        int textW = fm.stringWidth(text);
        int padX = sceneUnit * 6;
        int padY = sceneUnit * 4;
        int boxW = textW + padX * 2;
        int boxH = fm.getHeight() + padY * 2;

        boxW = ((boxW + sceneUnit - 1) / sceneUnit) * sceneUnit;
        boxH = ((boxH + sceneUnit - 1) / sceneUnit) * sceneUnit;

        int bx = cx - boxW / 2;
        int minX = sceneUnit * 6;
        int maxX = canvasW - sceneUnit * 6 - boxW;
        if (bx < minX) {
            bx = minX;
        }
        if (bx > maxX) {
            bx = maxX;
        }

        int tailH = sceneUnit * 4;
        int by = targetTopY - sceneUnit * 2 - tailH - boxH;
        if (by < sceneUnit * 6) {
            by = sceneUnit * 6;
        }

        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(bx + sceneUnit * 2, by, boxW - sceneUnit * 4, boxH);
        g.fillRect(bx, by + sceneUnit * 2, boxW, boxH - sceneUnit * 4);

        g.setColor(PixelTheme.PARCHMENT_LIGHT);
        g.fillRect(bx + sceneUnit * 2, by + sceneUnit * 2,
                boxW - sceneUnit * 4, boxH - sceneUnit * 4);

        int tailCx = cx;
        if (tailCx < bx + sceneUnit * 6) {
            tailCx = bx + sceneUnit * 6;
        }
        if (tailCx > bx + boxW - sceneUnit * 6) {
            tailCx = bx + boxW - sceneUnit * 6;
        }
        g.setColor(PixelTheme.OUTLINE);
        g.fillRect(tailCx - sceneUnit * 3, by + boxH - sceneUnit * 2, sceneUnit * 6, sceneUnit * 4);
        g.fillRect(tailCx - sceneUnit * 2, by + boxH + sceneUnit * 2, sceneUnit * 4, sceneUnit * 2);
        g.setColor(PixelTheme.PARCHMENT_LIGHT);
        g.fillRect(tailCx - sceneUnit * 2, by + boxH - sceneUnit * 2, sceneUnit * 4, sceneUnit * 4);

        g.setColor(PixelTheme.TEXT_DARK);
        int textX = bx + (boxW - textW) / 2;
        int textY = by + (boxH - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(text, textX, textY);
    }

    /**
     * 0~15분: 아늑한 방 러그 위의 하얀 알
     */
    public static class EggStage extends PetStage {

        private int computeShakeX(TimerData data, int tick, int charUnit) {
            if (data.isRunning() && !data.isVisualResting() && !data.isFinished()) {
                int cycle = tick % 12;
                if (cycle == 1) {
                    return -charUnit;
                }
                if (cycle == 3) {
                    return charUnit;
                }
            }
            return 0;
        }

        @Override
        public void drawCharacter(Graphics2D g, int w, int h, TimerData data, int tick) {
            int su = computeSceneUnit(w, h);
            int cu = computeCharUnit(w, h);
            int cx = w / 2;
            int floorY = computeFloorY(h, su);
            int rugGroundY = floorY + su * 22;

            BufferedImage rug = PixelSprites.getCottageRug();
            PixelArt.drawBottomCenter(g, rug, cx, rugGroundY, su, 0, 0);

            BufferedImage egg = PixelSprites.getEgg(data.getEggCrackLevel());
            int standY = rugGroundY - su * 3;
            int shakeX = computeShakeX(data, tick, cu);
            PixelArt.drawBottomCenter(g, egg, cx, standY, cu, shakeX, 0);
        }

        @Override
        public void drawBubble(Graphics2D g, int w, int h, TimerData data, int tick) {
            if (data.isVisualResting()) {
                return;
            }
            int su = computeSceneUnit(w, h);
            int cu = computeCharUnit(w, h);
            int floorY = computeFloorY(h, su);
            int standY = floorY + su * 19;
            BufferedImage egg = PixelSprites.getEgg(data.getEggCrackLevel());
            int spriteTop = standY - egg.getHeight() * cu + cu * 2;
            drawSpeechBubble(g, data.getStageDialogue(), w / 2, spriteTop, w, su);
        }
    }

    /**
     * 15~45분: 노란 병아리(15~30분) 및 흰 병아리(30~45분), 휴식 시 다리를 감추고 엎드려 잠
     */
    public static class ChickStage extends PetStage {

        private int computeHopYpx(TimerData data, int tick, int sceneUnit) {
            if (data.isRunning() && !data.isVisualResting() && !data.isFinished()) {
                if ((tick / 4) % 2 == 1) {
                    return -sceneUnit * 2;
                }
            }
            return 0;
        }

        private BufferedImage getSprite(TimerData data) {
            boolean sleeping = data.isVisualResting();
            if (data.getLifeStageIndex() >= 2) {
                return PixelSprites.getWhiteChick(sleeping);
            }
            return PixelSprites.getYellowChick(sleeping);
        }

        @Override
        public void drawCharacter(Graphics2D g, int w, int h, TimerData data, int tick) {
            int su = computeSceneUnit(w, h);
            int cu = computeCharUnit(w, h);
            int cx = w / 2;
            int floorY = computeFloorY(h, su);
            int rugGroundY = floorY + su * 22;

            BufferedImage rug = PixelSprites.getCottageRug();
            PixelArt.drawBottomCenter(g, rug, cx, rugGroundY, su, 0, 0);

            BufferedImage sprite = getSprite(data);
            int standY = rugGroundY - su * 3;
            if (data.isVisualResting()) {
                standY = rugGroundY - su * 2;
            }
            int hopY = computeHopYpx(data, tick, su);
            PixelArt.drawBottomCenter(g, sprite, cx, standY, cu, 0, hopY);
        }

        @Override
        public void drawBubble(Graphics2D g, int w, int h, TimerData data, int tick) {
            if (data.isVisualResting()) {
                return;
            }
            int su = computeSceneUnit(w, h);
            int cu = computeCharUnit(w, h);
            int floorY = computeFloorY(h, su);
            int standY = floorY + su * 19;
            BufferedImage sprite = getSprite(data);
            int hopY = computeHopYpx(data, tick, su);
            int spriteTop = standY - sprite.getHeight() * cu + hopY;
            drawSpeechBubble(g, data.getStageDialogue(), w / 2, spriteTop, w, su);
        }
    }

    /**
     * 45~720분: 성체 닭 (바닥에서는 다리 감추고 엎드려 자고, 책상에서는 고개를 책상에 대고 낮잠)
     */
    public static class RoosterStage extends PetStage {

        public static int getAwakeStandY(int floorY, int lifeStage, int su, int cu) {
            return computeStandY(floorY, lifeStage, false, su, cu);
        }

        private static int computeStandY(int floorY, int lifeStage, boolean sleeping, int su, int cu) {
            if (lifeStage <= 3) {
                if (sleeping) {
                    return floorY + su * 20;
                }
                return floorY + su * 18;
            }
            if (lifeStage <= 7) {
                int surfaceTopY = floorY - su * 2;
                if (sleeping) {
                    return surfaceTopY + 18 * cu;
                }
                return surfaceTopY + 13 * cu;
            }
            if (lifeStage <= 10) {
                return floorY + su * 13;
            }
            if (lifeStage <= 14) {
                return floorY + su * 17;
            }
            return floorY + su * 18;
        }

        private int computeHopYpx(TimerData data, int lifeStage, int tick, int su) {
            if (data.isVisualResting()) {
                if (lifeStage >= 8 && lifeStage <= 14) {
                    if ((tick / 6) % 2 == 1) {
                        return -su;
                    }
                }
                return 0;
            }
            if (data.isFinished()) {
                if ((tick / 3) % 2 == 1) {
                    return -su * 2;
                }
                return 0;
            }
            if (data.isRunning()) {
                if (lifeStage >= 4 && lifeStage <= 7) {
                    if ((tick / 8) % 2 == 1) {
                        return -su;
                    }
                } else {
                    if ((tick / 6) % 2 == 1) {
                        return -su * 2;
                    }
                }
            }
            return 0;
        }

        @Override
        public void drawCharacter(Graphics2D g, int w, int h, TimerData data, int tick) {
            int su = computeSceneUnit(w, h);
            int cu = computeCharUnit(w, h);
            int cx = w / 2;
            int floorY = computeFloorY(h, su);
            int lifeStage = data.getLifeStageIndex();
            boolean sleeping = data.isVisualResting();

            if (lifeStage <= 3) {
                BufferedImage rug = PixelSprites.getCottageRug();
                PixelArt.drawBottomCenter(g, rug, cx, floorY + su * 22, su, 0, 0);
            } else if (lifeStage >= 15) {
                BufferedImage towel = PixelSprites.getBeachTowel();
                PixelArt.drawBottomCenter(g, towel, cx, floorY + su * 22, su, 0, 0);
                if (sleeping) {
                    return;
                }
            }

            int standY = computeStandY(floorY, lifeStage, sleeping, su, cu);
            int hopY = computeHopYpx(data, lifeStage, tick, su);

            // 0~180분(방/책상) 휴식: 방석 위 웅크림 또는 책상 위 낮잠
            // 180~300분(학교/회사) 휴식: ^ ^ 웃는 눈으로 음악 들으며 여유롭게 서 있음
            BufferedImage base;
            int overlayShiftYpx = hopY;
            if (sleeping && lifeStage <= 3) {
                base = PixelSprites.getRoosterSleepNestled();
                overlayShiftYpx = 4 * cu;
            } else if (sleeping && lifeStage >= 4 && lifeStage <= 7) {
                base = PixelSprites.getRoosterBase(true);
            } else if (sleeping && lifeStage >= 8 && lifeStage <= 14) {
                base = PixelSprites.getRoosterHappy();
            } else {
                base = PixelSprites.getRoosterBase(false);
            }
            PixelArt.drawBottomCenter(g, base, cx, standY, cu, 0, hopY);
            drawOutfits(g, cx, standY, lifeStage, sleeping, cu, overlayShiftYpx);
        }

        /**
         * 장면 전환 중 걸어서 입장/퇴장하는 성체 수탉(정면, 바닥 러그/타월 제외)을 그린다.
         */
        public static void drawWalkingRooster(Graphics2D g, int cx, int standY,
                int lifeStage, int cu, int stepFrame, int hopYpx) {
            BufferedImage base = PixelSprites.getRoosterWalk(stepFrame);
            PixelArt.drawBottomCenter(g, base, cx, standY, cu, 0, hopYpx);
            drawOutfits(g, cx, standY, lifeStage, false, cu, hopYpx);
        }

        /**
         * 장면 전환 중 진행 방향(우/좌)을 보고 걸어가는 옆모습 성체 수탉(의상 포함)을 그린다.
         */
        public static void drawSideWalkingRooster(Graphics2D g, int cx, int standY,
                int lifeStage, int cu, int stepFrame, int hopYpx, boolean faceRight) {
            BufferedImage base = PixelSprites.getRoosterSideWalk(stepFrame, faceRight);
            PixelArt.drawBottomCenter(g, base, cx, standY, cu, 0, hopYpx);
            drawSideOutfits(g, cx, standY, lifeStage, cu, hopYpx, faceRight);
        }

        private static void drawSideOutfits(Graphics2D g, int cx, int standY, int lifeStage,
                int cu, int hopYpx, boolean faceRight) {
            if (lifeStage >= 4 && lifeStage <= 7) {
                if (lifeStage == 7) {
                    PixelArt.drawBottomCenter(g, PixelSprites.getSideGlassesOverlay(faceRight),
                            cx, standY, cu, 0, hopYpx);
                }
            } else if (lifeStage >= 8 && lifeStage <= 10) {
                PixelArt.drawBottomCenter(g, PixelSprites.getSideGradGownOverlay(faceRight),
                        cx, standY, cu, 0, hopYpx);
                if (lifeStage >= 9) {
                    PixelArt.drawBottomCenter(g, PixelSprites.getSideGradCapOverlay(faceRight),
                            cx, standY, cu, 0, hopYpx);
                }
                PixelArt.drawBottomCenter(g, PixelSprites.getSideGlassesOverlay(faceRight),
                        cx, standY, cu, 0, hopYpx);
                if (lifeStage >= 10) {
                    PixelArt.drawBottomCenter(g, PixelSprites.getSidePenOverlay(faceRight),
                            cx, standY, cu, 0, hopYpx);
                }
            } else if (lifeStage >= 11 && lifeStage <= 14) {
                PixelArt.drawBottomCenter(g, PixelSprites.getSideSuitOverlay(faceRight),
                        cx, standY, cu, 0, hopYpx);
                PixelArt.drawBottomCenter(g, PixelSprites.getSideGlassesOverlay(faceRight),
                        cx, standY, cu, 0, hopYpx);
            } else if (lifeStage >= 15) {
                PixelArt.drawBottomCenter(g, PixelSprites.getSideHawaiianOverlay(faceRight),
                        cx, standY, cu, 0, hopYpx);
                PixelArt.drawBottomCenter(g, PixelSprites.getSideSunglassesOverlay(faceRight),
                        cx, standY, cu, 0, hopYpx);
            }
        }

        private static void drawOutfits(Graphics2D g, int cx, int standY, int lifeStage,
                boolean sleeping, int cu, int overlayShiftYpx) {
            if (lifeStage >= 4 && lifeStage <= 7) {
                if (lifeStage == 7 && !sleeping) {
                    PixelArt.drawBottomCenter(g, PixelSprites.getGlassesOverlay(),
                            cx, standY, cu, 0, overlayShiftYpx);
                }
            } else if (lifeStage >= 8 && lifeStage <= 10) {
                PixelArt.drawBottomCenter(g, PixelSprites.getGradGownOverlay(),
                        cx, standY, cu, 0, overlayShiftYpx);
                if (lifeStage >= 9) {
                    PixelArt.drawBottomCenter(g, PixelSprites.getGradCapOverlay(),
                            cx, standY, cu, 0, overlayShiftYpx);
                }
                PixelArt.drawBottomCenter(g, PixelSprites.getGlassesOverlay(),
                        cx, standY, cu, 0, overlayShiftYpx);
                if (lifeStage >= 10) {
                    PixelArt.drawBottomCenter(g, PixelSprites.getPenOverlay(),
                            cx, standY, cu, 0, overlayShiftYpx);
                }
            } else if (lifeStage >= 11 && lifeStage <= 14) {
                PixelArt.drawBottomCenter(g, PixelSprites.getSuitOverlay(),
                        cx, standY, cu, 0, overlayShiftYpx);
                PixelArt.drawBottomCenter(g, PixelSprites.getGlassesOverlay(),
                        cx, standY, cu, 0, overlayShiftYpx);
            } else if (lifeStage >= 15) {
                PixelArt.drawBottomCenter(g, PixelSprites.getHawaiianOverlay(),
                        cx, standY, cu, 0, overlayShiftYpx);
                if (!sleeping) {
                    PixelArt.drawBottomCenter(g, PixelSprites.getSunglassesOverlay(),
                            cx, standY, cu, 0, overlayShiftYpx);
                }
            }
        }

        @Override
        public void drawBubble(Graphics2D g, int w, int h, TimerData data, int tick) {
            if (data.isVisualResting()) {
                return;
            }
            int su = computeSceneUnit(w, h);
            int cu = computeCharUnit(w, h);
            int floorY = computeFloorY(h, su);
            int lifeStage = data.getLifeStageIndex();

            int standY = computeStandY(floorY, lifeStage, false, su, cu);
            int hopY = computeHopYpx(data, lifeStage, tick, su);
            BufferedImage base = PixelSprites.getRoosterBase(false);
            int spriteTop = standY - base.getHeight() * cu + hopY;
            drawSpeechBubble(g, data.getStageDialogue(), w / 2, spriteTop, w, su);
        }
    }
}
