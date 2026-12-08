import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.image.BufferedImage;

/**
 * 챕터/장소 전환 시 걸어가기(방->공부방), 버스(공부방->졸업식),
 * 지하철(졸업식->회사), 슈퍼카 드라이브(회사->휴양지) 애니메이션을 관리하고 그리는 클래스
 */
public class SceneTransition {

    public static final int TYPE_NONE = 0;
    public static final int TYPE_WALK = 1;
    public static final int TYPE_BUS = 2;
    public static final int TYPE_SUBWAY = 3;
    public static final int TYPE_SUPERCAR = 4;

    public static final int PHASE_EXIT = 0;
    public static final int PHASE_TRAVEL = 1;
    public static final int PHASE_ENTER = 2;

    private boolean active;
    private int type;
    private int phase;
    private int phaseFrame;

    private int fromStage;
    private int toStage;
    private int fromBookCount;
    private int toBookCount;
    private int fromGoldCount;
    private int toGoldCount;

    public SceneTransition() {
        cancel();
    }

    public boolean isActive() {
        return this.active;
    }

    public int getType() {
        return this.type;
    }

    public int getPhase() {
        return this.phase;
    }

    public int getPhaseFrame() {
        return this.phaseFrame;
    }

    public void cancel() {
        this.active = false;
        this.type = TYPE_NONE;
        this.phase = PHASE_EXIT;
        this.phaseFrame = 0;
    }

    /**
     * 이전 장소와 새 장소에 맞는 전환 타입을 결정하여 애니메이션을 시작한다.
     */
    public void start(int fromLocation, int toLocation, int fromStage, int toStage,
            int fromBookCount, int toBookCount, int fromGoldCount, int toGoldCount) {
        int determinedType = resolveType(fromLocation, toLocation);
        if (determinedType == TYPE_NONE) {
            cancel();
            return;
        }
        this.type = determinedType;
        this.fromStage = fromStage;
        this.toStage = toStage;
        this.fromBookCount = fromBookCount;
        this.toBookCount = toBookCount;
        this.fromGoldCount = fromGoldCount;
        this.toGoldCount = toGoldCount;
        this.phase = PHASE_EXIT;
        this.phaseFrame = 0;
        this.active = true;
    }

    /**
     * 결정론적 검증 및 컷씬 테스트를 위해 특정 단계와 프레임 상태를 직접 설정한다.
     */
    public void setPreviewState(int type, int fromStage, int toStage,
            int fromBookCount, int toBookCount, int fromGoldCount, int toGoldCount,
            int phase, int phaseFrame) {
        this.type = type;
        this.fromStage = fromStage;
        this.toStage = toStage;
        this.fromBookCount = fromBookCount;
        this.toBookCount = toBookCount;
        this.fromGoldCount = fromGoldCount;
        this.toGoldCount = toGoldCount;
        this.phase = phase;
        this.phaseFrame = phaseFrame;
        this.active = (type != TYPE_NONE);
    }

    private int resolveType(int fromLocation, int toLocation) {
        if (toLocation <= fromLocation) {
            return TYPE_NONE;
        }
        if (toLocation == 1) {
            return TYPE_WALK;
        }
        if (toLocation == 2) {
            return TYPE_BUS;
        }
        if (toLocation == 3) {
            return TYPE_SUBWAY;
        }
        if (toLocation == 4) {
            return TYPE_SUPERCAR;
        }
        return TYPE_NONE;
    }

    private int getExitFrames() {
        if (this.type == TYPE_BUS) {
            return 20;
        }
        return 18;
    }

    private int getTravelFrames() {
        if (this.type == TYPE_BUS || this.type == TYPE_SUBWAY) {
            return 32;
        }
        if (this.type == TYPE_SUPERCAR) {
            return 30;
        }
        return 0;
    }

    private int getEnterFrames() {
        if (this.type == TYPE_WALK) {
            return 22;
        }
        if (this.type == TYPE_SUPERCAR) {
            return 32;
        }
        return 20;
    }

    /**
     * 50ms(20 FPS) 틱마다 1프레임씩 전환 상태를 전진시킨다.
     */
    public void advanceFrame() {
        if (!this.active) {
            return;
        }
        this.phaseFrame = this.phaseFrame + 1;
        if (this.phase == PHASE_EXIT) {
            if (this.phaseFrame >= getExitFrames()) {
                this.phaseFrame = 0;
                if (getTravelFrames() > 0) {
                    this.phase = PHASE_TRAVEL;
                } else {
                    this.phase = PHASE_ENTER;
                }
            }
        } else if (this.phase == PHASE_TRAVEL) {
            if (this.phaseFrame >= getTravelFrames()) {
                this.phaseFrame = 0;
                this.phase = PHASE_ENTER;
            }
        } else if (this.phase == PHASE_ENTER) {
            if (this.phaseFrame >= getEnterFrames()) {
                cancel();
            }
        }
    }

    /**
     * 현재 전환 단계(퇴장 / 이동 컷씬 / 입장)를 캔버스에 그린다.
     */
    public void draw(Graphics2D g, int w, int h, double dayPhase, int animTick, int su, int cu) {
        if (!this.active) {
            return;
        }
        int ix = su * 3;
        int iy = su * 3;
        int iw = w - su * 6;
        int ih = h - su * 6;
        int midX = ix + iw / 2;
        int floorY = iy + (int) (ih * 0.67);

        if (this.phase == PHASE_EXIT) {
            drawExitPhase(g, w, h, ix, iy, iw, ih, midX, floorY, dayPhase, animTick, su, cu);
        } else if (this.phase == PHASE_TRAVEL) {
            drawTravelPhase(g, w, h, ix, iy, iw, ih, dayPhase, animTick, su);
        } else if (this.phase == PHASE_ENTER) {
            drawEnterPhase(g, w, h, ix, iy, iw, ih, midX, floorY, dayPhase, animTick, su, cu);
        }
    }

    private void drawExitPhase(Graphics2D g, int w, int h, int ix, int iy, int iw, int ih,
            int midX, int floorY, double dayPhase, int animTick, int su, int cu) {
        int totalFrames = getExitFrames();
        PixelScene.drawBackground(g, 0, 0, w, h, this.fromStage, this.fromGoldCount,
                false, dayPhase, animTick, su, true);

        Shape oldClip = g.getClip();
        g.clipRect(ix, iy, iw, ih);

        if (this.fromStage <= 3) {
            BufferedImage rug = PixelSprites.getCottageRug();
            PixelArt.drawBottomCenter(g, rug, midX, floorY + su * 22, su, 0, 0);
        } else if (this.fromStage >= 15) {
            BufferedImage towel = PixelSprites.getBeachTowel();
            PixelArt.drawBottomCenter(g, towel, midX, floorY + su * 22, su, 0, 0);
        }

        int charX = midX;
        int standY = PetStage.RoosterStage.getAwakeStandY(floorY, this.fromStage, su, cu);
        int bobY = 0;
        int stepFrame = 0;

        boolean walkSideFacingRight = true;
        boolean useSideProfile = true;

        if (this.fromStage >= 4 && this.fromStage <= 7) {
            int surfaceTopY = floorY - su * 2;
            if (this.phaseFrame < 3) {
                double standProg = (double) this.phaseFrame / 2.0;
                standY = surfaceTopY + 13 * cu - (int) Math.round(standProg * (double) (2 * cu));
                charX = midX;
                useSideProfile = false;
            } else {
                double walkProg = (double) (this.phaseFrame - 3) / (double) Math.max(1, totalFrames - 4);
                if (walkProg > 1.0) {
                    walkProg = 1.0;
                }
                int endX = ix + iw + 16 * cu;
                charX = midX + (int) Math.round(walkProg * (double) (endX - midX));
                standY = surfaceTopY + 11 * cu;
                stepFrame = this.phaseFrame / 2;
                if (stepFrame % 2 == 1) {
                    bobY = -su;
                }
            }
        } else {
            double walkProg = (double) this.phaseFrame / (double) Math.max(1, totalFrames - 1);
            int endX = ix + iw + 16 * cu;
            charX = midX + (int) Math.round(walkProg * (double) (endX - midX));
            stepFrame = this.phaseFrame / 2;
            if (stepFrame % 2 == 1) {
                bobY = -su * 2;
            }
            if (walkProg > 0.05 && walkProg < 0.90) {
                drawDustPuffs(g, charX - 10 * cu, standY - su * 2, su, -1, this.phaseFrame);
            }
        }

        if (useSideProfile) {
            PetStage.RoosterStage.drawSideWalkingRooster(
                    g, charX, standY, this.fromStage, cu, stepFrame, bobY, walkSideFacingRight);
        } else {
            PetStage.RoosterStage.drawWalkingRooster(
                    g, charX, standY, this.fromStage, cu, stepFrame, bobY);
        }
        g.setClip(oldClip);

        PixelScene.drawForeground(g, 0, 0, w, h, this.fromStage, this.fromBookCount,
                false, dayPhase, animTick, su, false);

        int rem = totalFrames - 1 - this.phaseFrame;
        if (rem <= 2) {
            int[] alphas = {145, 95, 45};
            drawFadeVeil(g, ix, iy, iw, ih, alphas[rem]);
        }
    }

    private void drawTravelPhase(Graphics2D g, int w, int h, int ix, int iy, int iw, int ih,
            double dayPhase, int animTick, int su) {
        int totalFrames = getTravelFrames();
        PixelScene.drawWoodFrame(g, 0, 0, w, h, su);

        Shape oldClip = g.getClip();
        g.clipRect(ix, iy, iw, ih);

        double progress = (double) this.phaseFrame / (double) Math.max(1, totalFrames - 1);
        PixelScene.drawTravelCutscene(g, ix, iy, iw, ih, this.type, progress, dayPhase, animTick, su);

        if (this.phaseFrame <= 2) {
            int[] fadeIn = {145, 95, 45};
            drawFadeVeil(g, ix, iy, iw, ih, fadeIn[this.phaseFrame]);
        } else {
            int rem = totalFrames - 1 - this.phaseFrame;
            if (rem <= 2) {
                int[] fadeOut = {145, 95, 45};
                drawFadeVeil(g, ix, iy, iw, ih, fadeOut[rem]);
            }
        }
        g.setClip(oldClip);
    }

    private void drawEnterPhase(Graphics2D g, int w, int h, int ix, int iy, int iw, int ih,
            int midX, int floorY, double dayPhase, int animTick, int su, int cu) {
        int totalFrames = getEnterFrames();
        boolean showStaticCar = (this.type != TYPE_SUPERCAR);
        PixelScene.drawBackground(g, 0, 0, w, h, this.toStage, this.toGoldCount,
                false, dayPhase, animTick, su, showStaticCar);

        Shape oldClip = g.getClip();
        g.clipRect(ix, iy, iw, ih);

        boolean showDeskWings = false;
        if (this.type == TYPE_WALK && this.toStage >= 4 && this.toStage <= 7) {
            int surfaceTopY = floorY - su * 2;
            int charX;
            int standY;
            int stepFrame = 0;
            int bobY = 0;
            if (this.phaseFrame < 18) {
                double walkProg = (double) this.phaseFrame / 17.0;
                int startX = ix - 14 * cu;
                charX = startX + (int) Math.round(walkProg * (double) (midX - startX));
                standY = surfaceTopY + 11 * cu;
                stepFrame = this.phaseFrame / 2;
                if (this.phaseFrame >= 16) {
                    stepFrame = 0;
                } else if (stepFrame % 2 == 1) {
                    bobY = -su;
                }
                PetStage.RoosterStage.drawSideWalkingRooster(
                        g, charX, standY, this.toStage, cu, stepFrame, bobY, true);
            } else {
                double sitProg = (double) (this.phaseFrame - 18) / 3.0;
                charX = midX;
                standY = surfaceTopY + 11 * cu + (int) Math.round(sitProg * (double) (2 * cu));
                if (this.phaseFrame >= 20) {
                    showDeskWings = true;
                }
                PetStage.RoosterStage.drawWalkingRooster(
                        g, charX, standY, this.toStage, cu, 0, 0);
            }
        } else if (this.type == TYPE_SUPERCAR) {
            drawResortSupercarEnter(g, ix, iw, floorY, midX, su, cu);
        } else {
            double walkProg = (double) this.phaseFrame / (double) Math.max(1, totalFrames - 1);
            int startX = ix - 14 * cu;
            int charX = startX + (int) Math.round(walkProg * (double) (midX - startX));
            int standY = PetStage.RoosterStage.getAwakeStandY(floorY, this.toStage, su, cu);
            int stepFrame = this.phaseFrame / 2;
            int bobY = 0;
            if (this.phaseFrame >= totalFrames - 2) {
                PetStage.RoosterStage.drawWalkingRooster(
                        g, charX, standY, this.toStage, cu, 0, 0);
            } else {
                if (stepFrame % 2 == 1) {
                    bobY = -su * 2;
                }
                if (walkProg > 0.10) {
                    drawDustPuffs(g, charX - 10 * cu, standY - su * 2, su, -1, this.phaseFrame);
                }
                PetStage.RoosterStage.drawSideWalkingRooster(
                        g, charX, standY, this.toStage, cu, stepFrame, bobY, true);
            }
        }

        g.setClip(oldClip);

        PixelScene.drawForeground(g, 0, 0, w, h, this.toStage, this.toBookCount,
                false, dayPhase, animTick, su, showDeskWings);

        if (this.phaseFrame <= 2) {
            int[] fadeIn = {145, 95, 45};
            drawFadeVeil(g, ix, iy, iw, ih, fadeIn[this.phaseFrame]);
        }
    }

    private void drawResortSupercarEnter(Graphics2D g, int ix, int iw, int floorY,
            int midX, int su, int cu) {
        int beachY = floorY - su * 4;
        int[] carRect = PixelScene.computeSupercarRect(ix, iw, beachY, midX, su);
        BufferedImage car = PixelSprites.getSupercar();
        BufferedImage towel = PixelSprites.getBeachTowel();

        if (this.phaseFrame < 16) {
            if (carRect != null) {
                int targetX = carRect[0];
                int carY = carRect[1];
                int carW = carRect[2];
                int carH = carRect[3];
                double t = (double) this.phaseFrame / 15.0;
                double easeOut = 1.0 - (1.0 - t) * (1.0 - t);
                int startX = ix - carW - su * 4;
                int drawX = startX + (int) Math.round(easeOut * (double) (targetX - startX));

                g.setColor(new Color(148, 118, 66, 120));
                g.fillRect(drawX + su * 3, carY + carH - su * 3, carW - su * 6, su * 2);
                g.drawImage(car, drawX, carY, carW, carH, null);

                // 차 안의 선글라스 닭 실루엣
                int dScale = Math.max(1, carW / car.getWidth());
                g.setColor(new Color(255, 252, 245));
                g.fillRect(drawX + dScale * 20, carY + dScale * 4, dScale * 4, dScale * 2);
                g.setColor(new Color(224, 56, 56));
                g.fillRect(drawX + dScale * 21, carY + dScale * 3, dScale * 2, dScale);
                g.setColor(new Color(34, 34, 42));
                g.fillRect(drawX + dScale * 21, carY + dScale * 4, dScale * 3, dScale);

                if (this.phaseFrame < 13) {
                    drawDustPuffs(g, drawX - su * 2, carY + carH - su * 3, su, -1, this.phaseFrame);
                }
            }
            PixelArt.drawBottomCenter(g, towel, midX, floorY + su * 22, su, 0, 0);
        } else {
            int carDoorX = midX + su * 26;
            if (carRect != null) {
                g.setColor(new Color(148, 118, 66, 120));
                g.fillRect(carRect[0] + su * 3, carRect[1] + carRect[3] - su * 3,
                        carRect[2] - su * 6, su * 2);
                g.drawImage(car, carRect[0], carRect[1], carRect[2], carRect[3], null);
                carDoorX = Math.max(midX + su * 14, carRect[0] - su * 2);
            }
            PixelArt.drawBottomCenter(g, towel, midX, floorY + su * 22, su, 0, 0);

            int walkFrame = this.phaseFrame - 16;
            double wt = (double) walkFrame / 15.0;
            int startX = carDoorX;
            int startY = floorY + su * 8;
            int targetY = floorY + su * 18;
            int charX = startX + (int) Math.round(wt * (double) (midX - startX));
            int standY = startY + (int) Math.round(wt * (double) (targetY - startY));
            int stepFrame = walkFrame / 2;
            int bobY = 0;
            if (walkFrame >= 14) {
                PetStage.RoosterStage.drawWalkingRooster(
                        g, charX, standY, this.toStage, cu, 0, 0);
            } else {
                if (stepFrame % 2 == 1) {
                    bobY = -su * 2;
                }
                drawDustPuffs(g, charX + 10 * cu, standY - su * 2, su, 1, walkFrame);
                PetStage.RoosterStage.drawSideWalkingRooster(
                        g, charX, standY, this.toStage, cu, stepFrame, bobY, false);
            }
        }
    }

    private void drawDustPuffs(Graphics2D g, int baseX, int baseY, int su, int dirSign, int frame) {
        g.setColor(new Color(246, 240, 224, 155));
        for (int i = 0; i < 2; i = i + 1) {
            int dist = ((frame + i * 3) % 6) * su * 2;
            int px = baseX + dirSign * dist;
            int py = baseY - (i * su * 2);
            int pSize = Math.max(su, su * (3 - i));
            g.fillRect(px, py, pSize, pSize);
        }
    }

    private void drawFadeVeil(Graphics2D g, int ix, int iy, int iw, int ih, int alpha) {
        g.setColor(new Color(32, 24, 18, alpha));
        g.fillRect(ix, iy, iw, ih);
    }
}
