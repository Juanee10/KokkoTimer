import java.awt.Color;
import java.awt.image.BufferedImage;

/**
 * 고해상도 32x34 닭 캐릭터, 귀여운 동그란 안경/의상 오버레이,
 * 그리고 입체 금괴·돈다발·슈퍼카·러그·비치타월 도트 스프라이트를 정의하는 클래스
 */
public class PixelSprites {

    private static final Color O = PixelTheme.OUTLINE;
    private static final Color K = new Color(34, 34, 42);
    private static final Color k = new Color(68, 72, 88);

    // 알 / 본체 / 벼슬 / 볼터치 / 부리 / 발 색상
    private static final Color E = new Color(255, 250, 238);
    private static final Color e = new Color(224, 210, 186);

    private static final Color Y = new Color(255, 214, 70);
    private static final Color y = new Color(235, 162, 34);
    private static final Color o = new Color(218, 118, 28);

    private static final Color W = new Color(255, 252, 245);
    private static final Color w = new Color(224, 216, 204);

    private static final Color R = new Color(224, 56, 56);
    private static final Color r = new Color(166, 36, 42);
    private static final Color P = new Color(252, 166, 174);

    // 의상 / 안경테 / 금테 / 소품 색상
    private static final Color C = new Color(198, 72, 58);
    private static final Color c = new Color(142, 42, 36);
    private static final Color G = new Color(236, 184, 72);
    private static final Color g = new Color(156, 98, 48);
    private static final Color M = new Color(242, 224, 184);

    private static final Color B = new Color(56, 108, 192);
    private static final Color b = new Color(36, 72, 138);
    private static final Color D = new Color(64, 152, 92);
    private static final Color d = new Color(42, 106, 64);

    private static final Color N = new Color(46, 62, 94);
    private static final Color n = new Color(30, 40, 64);

    private static final Color T = new Color(48, 184, 168);
    private static final Color t = new Color(30, 132, 120);
    private static final Color H = new Color(252, 114, 102);

    private static final Color S = new Color(215, 242, 255, 78);
    private static final Color s = new Color(255, 255, 255);
    private static final Color q = new Color(132, 114, 100);

    private static final String BASE_KEYS = "OKkEeYyoWwRrPCcGgMBbDdNntTHSsq";
    private static final Color[] BASE_COLORS = {
        O, K, k,
        E, e,
        Y, y, o,
        W, w,
        R, r, P,
        C, c, G, g, M,
        B, b,
        D, d,
        N, n,
        t, T,
        H, S, s, q
    };

    // 1. 0~15분: 하얀 알 4단계 (20 x 22, 자연스러운 껍질 금과 부화 조짐)
    private static final String[] EGG = {
        ".......OOOOOO.......",
        ".....OOEEEEEEOO.....",
        "....OEEEEEEEEeeO....",
        "...OEEssEEEEEEeeO...",
        "..OEEsEEEEEEEEEeeO..",
        "..OEEEEEEEEEEEEeeO..",
        ".OEEEEEEEEEEEEEEeeO.",
        ".OEEEEEEEEEEEEEEeeO.",
        "OEEEEEEEEEEEEEEEEeeO",
        "OEEEEEEEEEEEEEEEEeeO",
        "OEEEEEEEEEEEEEEEEeeO",
        "OEEEEEEEEEEEEEEEEeeO",
        "OEEEEEEEEEEEEEEEEeeO",
        "OEEEEEEEEEEEEEEEEeeO",
        ".OEEEEEEEEEEEEEEeeO.",
        ".OEEEEEEEEEEEEEEeeO.",
        "..OEEEEEEEEEEEEeeO..",
        "..OEEEEEEEEEEEEeeO..",
        "...OOEEEEEEEEeeOO...",
        ".....OOOOOOOOOO.....",
        "....................",
        "...................."
    };

    private static final String[] EGG_CRACK1 = {
        ".......OOOOOO.......",
        ".....OOEEEEEEOO.....",
        "....OEEEEEEEEeeO....",
        "...OEEssEEEEEEeeO...",
        "..OEEsEEEEEEEEEeeO..",
        "..OEEEEEEEEEEEEeeO..",
        ".OEEEEqEEEEEEEEEeeO.",
        ".OEEEEEqqEEEEEEEeeO.",
        "OEEEEEqEqEEEEEEEEeeO",
        "OEEEEEEEEqEEEEEEEeeO",
        "OEEEEEEEEEEEEEEEEeeO",
        "OEEEEEEEEEEEEEEEEeeO",
        "OEEEEEEEEEEEEEEEEeeO",
        "OEEEEEEEEEEEEEEEEeeO",
        ".OEEEEEEEEEEEEEEeeO.",
        ".OEEEEEEEEEEEEEEeeO.",
        "..OEEEEEEEEEEEEeeO..",
        "..OEEEEEEEEEEEEeeO..",
        "...OOEEEEEEEEeeOO...",
        ".....OOOOOOOOOO.....",
        "....................",
        "...................."
    };

    private static final String[] EGG_CRACK2 = {
        ".......OOOOOO.......",
        ".....OOEEEEEEOO.....",
        "....OEEEEEEEEeeO....",
        "...OEEssEEEEEEeeO...",
        "..OEEsEEEEEEEEEeeO..",
        "..OEEEEEEqEEEEEeeO..",
        ".OEEEEEEEqqEEEEEeeO.",
        ".OEEEEEqEOqqEEEEeeO.",
        "OEEEEEqEOqEqEEEEEeeO",
        "OEEEEEqEEEEOqEEEEeeO",
        "OEEEEEEEEEEEOqEEEeeO",
        "OEEEEEEEEEEEEqqEEeeO",
        "OEEEEEEEEEEEEEEEEeeO",
        "OEEEEEEEEEEEEEEEEeeO",
        ".OEEEEEEEEEEEEEEeeO.",
        ".OEEEEEEEEEEEEEEeeO.",
        "..OEEEEEEEEEEEEeeO..",
        "..OEEEEEEEEEEEEeeO..",
        "...OOEEEEEEEEeeOO...",
        ".....OOOOOOOOOO.....",
        "....................",
        "...................."
    };

    private static final String[] EGG_CRACK3 = {
        ".......OOOOOO.......",
        ".....OOEEEEEEOO.....",
        "....OEEEEEEEEeeO....",
        "...OEEssEEEEEEeeO...",
        "..OEEsEEEEEEEEEeeO..",
        "..OEEEEEEqEEEEEeeO..",
        ".OEEEEEOOqOEEEEEeeO.",
        ".OEEEEEOYYOqqEEEeeO.",
        "OEEEEEqOYYYOOqEEEeeO",
        "OEEEEEqOYYYYOqEEEeeO",
        "OEEEEEEOOYYOOqEEEeeO",
        "OEEEEEEEEOOqqEEEEeeO",
        "OEEEEEEEEEEEEEEEEeeO",
        "OEEEEEEEEEEEEEEEEeeO",
        ".OEEEEEEEEEEEEEEeeO.",
        ".OEEEEEEEEEEEEEEeeO.",
        "..OEEEEEEEEEEEEeeO..",
        "..OEEEEEEEEEEEEeeO..",
        "...OOEEEEEEEEeeOO...",
        ".....OOOOOOOOOO.....",
        "...............OEO..",
        "...................."
    };

    // 2. 15~30분: 노란 병아리 (22 x 22, 소품 없음)
    private static final String[] CHICK_OPEN = {
        ".......OOOOOOOO.......",
        ".....OOYYYYYYYYOO.....",
        "....OYYYYYYYYYYyyO....",
        "...OYYYYYYYYYYYYyyO...",
        "..OYYYYYYYYYYYYYYyyO..",
        "..OYYYYYYYYYYYYYYyyO..",
        ".OYYYsKYYYYYYYYsKyyyO.",
        ".OYYYKKYYYYYYYYKKyyyO.",
        ".OYYPYYYYYooYYYYPyyyO.",
        ".OYYYYYYYYYYYYYYYYyyO.",
        ".OOYYYYYYYYYYYYYYYYOO.",
        "OYYOYYYYYYYYYYYYYYOyYO",
        "OyyOYYYYYYYYYYYYYYOyyO",
        "OyyOYYYYYYYYYYYYYYOyyO",
        ".OOYYYYYYYYYYYYYYYYOO.",
        "..OYYYYYYYYYYYYYYYYO..",
        "...OOYYYYYYYYYYYYOO...",
        ".....OOOOOOOOOOOO.....",
        "......OOooOOooOO......",
        "......OoooOOoooO......",
        "......OOOO..OOOO......",
        "......................"
    };

    // 엎드려 자는 노란 병아리 (다리 없이 러그 위에 쏙 포개진 형태, 22 x 22)
    private static final String[] CHICK_SLEEP = {
        "......................",
        "......................",
        "......................",
        "......................",
        ".......OOOOOOOO.......",
        ".....OOYYYYYYYYOO.....",
        "....OYYYYYYYYYYyyO....",
        "...OYYYYYYYYYYYYyyO...",
        "..OYYYYYYYYYYYYYYyyO..",
        "..OYYYYYYYYYYYYYYyyO..",
        ".OYYYYYYYYYYYYYYYYyO..",
        ".OYYOOOYYYYYYYYOOOyyO.",
        ".OYYPYYYYYooYYYYPyyyO.",
        ".OYYYYYYYYYYYYYYYYyyO.",
        ".OOYYYYYYYYYYYYYYYYOO.",
        "OYYOYYYYYYYYYYYYYYOyYO",
        "OyyOYYYYYYYYYYYYYYOyyO",
        "OyyOYYYYYYYYYYYYYYOyyO",
        ".OOYYYYYYYYYYYYYYYYOO.",
        "..OYYYYYYYYYYYYYYYYO..",
        "...OOYYYYYYYYYYYYOO...",
        ".....OOOOOOOOOOOO....."
    };

    // 3. 30~45분: 흰 병아리 (26 x 27, 조금 더 큰 흰 깃털 + 작은 새싹 벼슬, 소품 없음)
    private static final String[] WHITE_CHICK_OPEN = {
        "..........OOOOOO..........",
        ".........ORRRRRRO.........",
        ".......OOOWWWWWOOO........",
        ".....OOWWWWWWWWWWWOO......",
        "....OWWWWWWWWWWWWWwO......",
        "...OWWWWWWWWWWWWWWWwO.....",
        "..OWWWWWWWWWWWWWWWWWwO....",
        "..OWWWWWWWWWWWWWWWWWwO....",
        ".OWWWWsKWWWWWWWWsKWWWwO...",
        ".OWWWWKKWWWYYWWWKKWWWwO...",
        ".OWWPPWWWWYyyYWWWWPPwwO...",
        ".OWWWWWWWWWooWWWWWWWWwO...",
        ".OOWWWWWWWWWWWWWWWWWwOO...",
        "OWWOWWWWWWWWWWWWWWWWOwO...",
        "OwwOWWWWWWWWWWWWWWWWOwwO..",
        "OwwOWWWWWWWWWWWWWWWWOwwO..",
        "OwwOWWWWWWWWWWWWWWWWOwwO..",
        ".OOWWWWWWWWWWWWWWWWWwOO...",
        "..OWWWWWWWWWWWWWWWWWwO....",
        "...OWWWWWWWWWWWWWWWwO.....",
        "....OOOWWWWWWWWWWWOO......",
        "......OOOOOOOOOOOO........",
        ".......OOooOOooOO.........",
        "........OoooOoooO.........",
        ".......OoooO.OoooO........",
        ".......OOOO...OOOO........",
        ".........................."
    };

    // 엎드려 자는 흰 병아리 (다리 없이 러그 위에 쏙 포개진 형태, 26 x 27)
    private static final String[] WHITE_CHICK_SLEEP = {
        "..........................",
        "..........................",
        "..........................",
        "..........................",
        "..........OOOOOO..........",
        ".........ORRRRRRO.........",
        ".......OOOWWWWWOOO........",
        ".....OOWWWWWWWWWWWOO......",
        "....OWWWWWWWWWWWWWwO......",
        "...OWWWWWWWWWWWWWWWwO.....",
        "..OWWWWWWWWWWWWWWWWWwO....",
        "..OWWWWWWWWWWWWWWWWWwO....",
        ".OWWWWWWWWWWWWWWWWWWWwO...",
        ".OWWWOOOWWWYYWWWOOOWWwO...",
        ".OWWPPWWWWYyyYWWWWPPwwO...",
        ".OWWWWWWWWWooWWWWWWWWwO...",
        ".OOWWWWWWWWWWWWWWWWWwOO...",
        "OWWOWWWWWWWWWWWWWWWWOwO...",
        "OwwOWWWWWWWWWWWWWWWWOwwO..",
        "OwwOWWWWWWWWWWWWWWWWOwwO..",
        "OwwOWWWWWWWWWWWWWWWWOwwO..",
        ".OOWWWWWWWWWWWWWWWWWwOO...",
        "..OWWWWWWWWWWWWWWWWWwO....",
        "...OWWWWWWWWWWWWWWWwO.....",
        "....OOOWWWWWWWWWWWOO......",
        "......OOOOOOOOOOOO........",
        ".........................."
    };

    // 4. 45~720분: 순백 성체 수탉 베이스 (32 x 34)
    // 눈: cols 10..11, 20..21 (rows 10..11) / 볼: 7..8, 23..24 (row 12) / 부리: 14..17 (rows 11..13)
    private static final String[] ROOSTER_OPEN = {
        "................................",
        "...........OOOO..OOO............",
        "..........ORRRROORRRRO..........",
        "..........ORrRRRRRRrRO..........",
        ".........OORRRRRRRRRROO.........",
        "........OOWWWWWWWWWWWWOO........",
        ".......OWWWWWWWWWWWWWWWwO.......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        ".....OWWWWWWWWWWWWWWWWWWWwO.....",
        ".....OWWWWsKWWWWWWWWsKWWWwO.....",
        ".....OWWWWKKWWWYYWWWKKWWWwO.....",
        ".....OWPPWWWWWYyyYWWWWWPPwO.....",
        ".....OWWWWWWWWWooWWWWWWWWwO.....",
        "......OWWWWWWWWRRWWWWWWWwO......",
        ".....OOWWWWWWWWWWWWWWWWWwOO.....",
        "....OWWWWWWWWWWWWWWWWWWWWWwO....",
        "...OWWWWWWWWWWWWWWWWWWWWWWWwO...",
        "..OWwWWWWWWWWWWWWWWWWWWWWWWwwO..",
        "..OWwWWWWWWWWWWWWWWWWWWWWWWwwO..",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OwwwOOWWWWWWWWWWWWWWWWWWwOOwwO.",
        "..OOO.OWWWWWWWWWWWWWWWWWwO.OOO..",
        "......OWWWWWWWWWWWWWWWWWwO......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        ".......OWWWWWWWWWWWWWWWwO.......",
        "........OOWWWWWWWWWWWWOO........",
        "..........OOOOOOOOOOOO..........",
        "..........OOyyOOOOyyOO..........",
        "...........OyyO..OyyO...........",
        "..........OoooO..OoooO..........",
        "..........OOOOO..OOOOO.........."
    };

    // 기분 좋게 ^ ^ 웃는 성체 수탉 (졸업식·회사 휴식 전용, 32 x 34, 둥근 안경 렌즈 안쪽에 눈 정렬)
    private static final String[] ROOSTER_HAPPY = {
        "................................",
        "...........OOOO..OOO............",
        "..........ORRRROORRRRO..........",
        "..........ORrRRRRRRrRO..........",
        ".........OORRRRRRRRRROO.........",
        "........OOWWWWWWWWWWWWOO........",
        ".......OWWWWWWWWWWWWWWWwO.......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        ".....OWWWWWWWWWWWWWWWWWWWwO.....",
        ".....OWWWWKWWWWWWWWWWKWWWwO.....",
        ".....OWWWKWKWWWYYWWWKWKWWwO.....",
        ".....OWPPWWWWWYyyYWWWWWPPwO.....",
        ".....OWWWWWWWWWooWWWWWWWWwO.....",
        "......OWWWWWWWWRRWWWWWWWwO......",
        ".....OOWWWWWWWWWWWWWWWWWwOO.....",
        "....OWWWWWWWWWWWWWWWWWWWWWwO....",
        "...OWWWWWWWWWWWWWWWWWWWWWWWwO...",
        "..OWwWWWWWWWWWWWWWWWWWWWWWWwwO..",
        "..OWwWWWWWWWWWWWWWWWWWWWWWWwwO..",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OwwwOOWWWWWWWWWWWWWWWWWWwOOwwO.",
        "..OOO.OWWWWWWWWWWWWWWWWWwO.OOO..",
        "......OWWWWWWWWWWWWWWWWWwO......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        ".......OWWWWWWWWWWWWWWWwO.......",
        "........OOWWWWWWWWWWWWOO........",
        "..........OOOOOOOOOOOO..........",
        "..........OOyyOOOOyyOO..........",
        "...........OyyO..OyyO...........",
        "..........OoooO..OoooO..........",
        "..........OOOOO..OOOOO.........."
    };

    // 걷기 애니메이션 왼발 들기 (0~29행은 ROOSTER_OPEN과 동일, 30~33행 다리만 교차)
    private static final String[] ROOSTER_WALK_L = {
        "................................",
        "...........OOOO..OOO............",
        "..........ORRRROORRRRO..........",
        "..........ORrRRRRRRrRO..........",
        ".........OORRRRRRRRRROO.........",
        "........OOWWWWWWWWWWWWOO........",
        ".......OWWWWWWWWWWWWWWWwO.......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        ".....OWWWWWWWWWWWWWWWWWWWwO.....",
        ".....OWWWWsKWWWWWWWWsKWWWwO.....",
        ".....OWWWWKKWWWYYWWWKKWWWwO.....",
        ".....OWPPWWWWWYyyYWWWWWPPwO.....",
        ".....OWWWWWWWWWooWWWWWWWWwO.....",
        "......OWWWWWWWWRRWWWWWWWwO......",
        ".....OOWWWWWWWWWWWWWWWWWwOO.....",
        "....OWWWWWWWWWWWWWWWWWWWWWwO....",
        "...OWWWWWWWWWWWWWWWWWWWWWWWwO...",
        "..OWwWWWWWWWWWWWWWWWWWWWWWWwwO..",
        "..OWwWWWWWWWWWWWWWWWWWWWWWWwwO..",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OwwwOOWWWWWWWWWWWWWWWWWWwOOwwO.",
        "..OOO.OWWWWWWWWWWWWWWWWWwO.OOO..",
        "......OWWWWWWWWWWWWWWWWWwO......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        ".......OWWWWWWWWWWWWWWWwO.......",
        "........OOWWWWWWWWWWWWOO........",
        "..........OOOOOOOOOOOO..........",
        "..........OoooOOOOyyOO..........",
        "..........OOOOO..OyyO...........",
        ".................OoooO..........",
        ".................OOOOO.........."
    };

    // 걷기 애니메이션 오른발 들기 (0~29행은 ROOSTER_OPEN과 동일, 30~33행 다리만 교차)
    private static final String[] ROOSTER_WALK_R = {
        "................................",
        "...........OOOO..OOO............",
        "..........ORRRROORRRRO..........",
        "..........ORrRRRRRRrRO..........",
        ".........OORRRRRRRRRROO.........",
        "........OOWWWWWWWWWWWWOO........",
        ".......OWWWWWWWWWWWWWWWwO.......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        ".....OWWWWWWWWWWWWWWWWWWWwO.....",
        ".....OWWWWsKWWWWWWWWsKWWWwO.....",
        ".....OWWWWKKWWWYYWWWKKWWWwO.....",
        ".....OWPPWWWWWYyyYWWWWWPPwO.....",
        ".....OWWWWWWWWWooWWWWWWWWwO.....",
        "......OWWWWWWWWRRWWWWWWWwO......",
        ".....OOWWWWWWWWWWWWWWWWWwOO.....",
        "....OWWWWWWWWWWWWWWWWWWWWWwO....",
        "...OWWWWWWWWWWWWWWWWWWWWWWWwO...",
        "..OWwWWWWWWWWWWWWWWWWWWWWWWwwO..",
        "..OWwWWWWWWWWWWWWWWWWWWWWWWwwO..",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OwwwOOWWWWWWWWWWWWWWWWWWwOOwwO.",
        "..OOO.OWWWWWWWWWWWWWWWWWwO.OOO..",
        "......OWWWWWWWWWWWWWWWWWwO......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        ".......OWWWWWWWWWWWWWWWwO.......",
        "........OOWWWWWWWWWWWWOO........",
        "..........OOOOOOOOOOOO..........",
        "..........OOyyOOOOoooO..........",
        "...........OyyO..OOOOO..........",
        "..........OoooO.................",
        "..........OOOOO................."
    };

    private static final String[] ROOSTER_SLEEP = {
        "................................",
        "...........OOOO..OOO............",
        "..........ORRRROORRRRO..........",
        "..........ORrRRRRRRrRO..........",
        ".........OORRRRRRRRRROO.........",
        "........OOWWWWWWWWWWWWOO........",
        ".......OWWWWWWWWWWWWWWWwO.......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        ".....OWWWWWWWWWWWWWWWWWWWwO.....",
        ".....OWWWWWWWWWWWWWWWWWWWwO.....",
        ".....OWWWOOOWWWYYWWWOOOWWwO.....",
        ".....OWPPWWWWWYyyYWWWWWPPwO.....",
        ".....OWWWWWWWWWooWWWWWWWWwO.....",
        "......OWWWWWWWWRRWWWWWWWwO......",
        ".....OOWWWWWWWWWWWWWWWWWwOO.....",
        "....OWWWWWWWWWWWWWWWWWWWWWwO....",
        "...OWWWWWWWWWWWWWWWWWWWWWWWwO...",
        "..OWwWWWWWWWWWWWWWWWWWWWWWWwwO..",
        "..OWwWWWWWWWWWWWWWWWWWWWWWWwwO..",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OwwwOOWWWWWWWWWWWWWWWWWWwOOwwO.",
        "..OOO.OWWWWWWWWWWWWWWWWWwO.OOO..",
        "......OWWWWWWWWWWWWWWWWWwO......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        ".......OWWWWWWWWWWWWWWWwO.......",
        "........OOWWWWWWWWWWWWOO........",
        "..........OOOOOOOOOOOO..........",
        "..........OOyyOOOOyyOO..........",
        "...........OyyO..OyyO...........",
        "..........OoooO..OoooO..........",
        "..........OOOOO..OOOOO.........."
    };

    // 옆모습 정지 (오른쪽 방향, 32 x 34)
    private static final String[] ROOSTER_SIDE_STAND = {
        "................................",
        "..............OOO..OOO..........",
        "............OORRRRORRRO.........",
        "...........ORrRRRRRRRRRO........",
        "...........OORRRRRRRRROO........",
        "..........OOWWWWWWWWWWOO........",
        ".........OWWWWWWWWWWWWWwO.......",
        "........OWWWWWWWWWWWWWWWwO......",
        "........OWWWWWWWWWWWWWWWWwO.....",
        ".......OWWWWWWWWWWWWWWWWWwO.....",
        ".......OWWWWWWWWWWWWsKWWWwO.....",
        ".......OWWWWWWWWWWWWKKWWWWOOO...",
        ".......OWWWWWWWWWWPPWWWWWWYYYO..",
        "........OWWWWWWWWWWWWWWWWooOO...",
        ".........OWWWWWWWWWWWWWWRRO.....",
        "....OO..OOWWWWWWWWWWWWWOO.......",
        "...OWwOOWWWWWWWWWWWWWWWWOO......",
        "..OWwwWWWWWWWWWWWWWWWWWWWWwO....",
        "..OWwwwWWWWWOOWWWWWWOWWWWWwO....",
        "...OWwwWWWWOWWWWWWWWWOWWWWWwO...",
        "....OwwWWWWOWWWwwWWWWOWWWWWwO...",
        ".....OOWWWWOWWWwwwWWWOWWWWWwO...",
        "......OWWWWOWWWWwwwWWOWWWWWwO...",
        "......OWWWWWOOwwwwwOOWWWWWwO....",
        ".......OWWWWWWWOOOOOWWWWWwO.....",
        ".......OWWWWWWWWWWWWWWWWWwO.....",
        "........OWWWWWWWWWWWWWWWwO......",
        ".........OWWWWWWWWWWWWWwO.......",
        "..........OOWWWWWWWWWWOO........",
        "............OOOOOOOOOO..........",
        "............OyyO..OyyO..........",
        "............OyyO..OyyO..........",
        "............OoooO.OoooO.........",
        "............OOOOO.OOOOO........."
    };

    // 옆모습 걷기 1보 (0~29행 ROOSTER_SIDE_STAND와 동일, 뒷다리 뒤로 들고 앞다리 내디딤)
    private static final String[] ROOSTER_SIDE_WALK_1 = {
        "................................",
        "..............OOO..OOO..........",
        "............OORRRRORRRO.........",
        "...........ORrRRRRRRRRRO........",
        "...........OORRRRRRRRROO........",
        "..........OOWWWWWWWWWWOO........",
        ".........OWWWWWWWWWWWWWwO.......",
        "........OWWWWWWWWWWWWWWWwO......",
        "........OWWWWWWWWWWWWWWWWwO.....",
        ".......OWWWWWWWWWWWWWWWWWwO.....",
        ".......OWWWWWWWWWWWWsKWWWwO.....",
        ".......OWWWWWWWWWWWWKKWWWWOOO...",
        ".......OWWWWWWWWWWPPWWWWWWYYYO..",
        "........OWWWWWWWWWWWWWWWWooOO...",
        ".........OWWWWWWWWWWWWWWRRO.....",
        "....OO..OOWWWWWWWWWWWWWOO.......",
        "...OWwOOWWWWWWWWWWWWWWWWOO......",
        "..OWwwWWWWWWWWWWWWWWWWWWWWwO....",
        "..OWwwwWWWWWOOWWWWWWOWWWWWwO....",
        "...OWwwWWWWOWWWWWWWWWOWWWWWwO...",
        "....OwwWWWWOWWWwwWWWWOWWWWWwO...",
        ".....OOWWWWOWWWwwwWWWOWWWWWwO...",
        "......OWWWWOWWWWwwwWWOWWWWWwO...",
        "......OWWWWWOOwwwwwOOWWWWWwO....",
        ".......OWWWWWWWOOOOOWWWWWwO.....",
        ".......OWWWWWWWWWWWWWWWWWwO.....",
        "........OWWWWWWWWWWWWWWWwO......",
        ".........OWWWWWWWWWWWWWwO.......",
        "..........OOWWWWWWWWWWOO........",
        "............OOOOOOOOOO..........",
        "..........OyyO......OyyO........",
        ".........OoooO.......OyyO.......",
        ".........OOOOO.......OoooO......",
        ".....................OOOOO......"
    };

    // 옆모습 걷기 2보 (0~29행 ROOSTER_SIDE_STAND와 동일, 뒷다리 딛고 앞다리 앞으로 듬)
    private static final String[] ROOSTER_SIDE_WALK_2 = {
        "................................",
        "..............OOO..OOO..........",
        "............OORRRRORRRO.........",
        "...........ORrRRRRRRRRRO........",
        "...........OORRRRRRRRROO........",
        "..........OOWWWWWWWWWWOO........",
        ".........OWWWWWWWWWWWWWwO.......",
        "........OWWWWWWWWWWWWWWWwO......",
        "........OWWWWWWWWWWWWWWWWwO.....",
        ".......OWWWWWWWWWWWWWWWWWwO.....",
        ".......OWWWWWWWWWWWWsKWWWwO.....",
        ".......OWWWWWWWWWWWWKKWWWWOOO...",
        ".......OWWWWWWWWWWPPWWWWWWYYYO..",
        "........OWWWWWWWWWWWWWWWWooOO...",
        ".........OWWWWWWWWWWWWWWRRO.....",
        "....OO..OOWWWWWWWWWWWWWOO.......",
        "...OWwOOWWWWWWWWWWWWWWWWOO......",
        "..OWwwWWWWWWWWWWWWWWWWWWWWwO....",
        "..OWwwwWWWWWOOWWWWWWOWWWWWwO....",
        "...OWwwWWWWOWWWWWWWWWOWWWWWwO...",
        "....OwwWWWWOWWWwwWWWWOWWWWWwO...",
        ".....OOWWWWOWWWwwwWWWOWWWWWwO...",
        "......OWWWWOWWWWwwwWWOWWWWWwO...",
        "......OWWWWWOOwwwwwOOWWWWWwO....",
        ".......OWWWWWWWOOOOOWWWWWwO.....",
        ".......OWWWWWWWWWWWWWWWWWwO.....",
        "........OWWWWWWWWWWWWWWWwO......",
        ".........OWWWWWWWWWWWWWwO.......",
        "..........OOWWWWWWWWWWOO........",
        "............OOOOOOOOOO..........",
        ".............OyyO..OyyO.........",
        "............OyyO....OoooO.......",
        "............OoooO...OOOOO.......",
        "............OOOOO..............."
    };

    // 바닥(러그/단상/매트/비치타월) 위에 다리를 감추고 엎드려 자는 성체 닭 (정확히 4도트 아래 이동, 32 x 34)
    private static final String[] ROOSTER_SLEEP_NESTLED = {
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "...........OOOO..OOO............",
        "..........ORRRROORRRRO..........",
        "..........ORrRRRRRRrRO..........",
        ".........OORRRRRRRRRROO.........",
        "........OOWWWWWWWWWWWWOO........",
        ".......OWWWWWWWWWWWWWWWwO.......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        ".....OWWWWWWWWWWWWWWWWWWWwO.....",
        ".....OWWWWWWWWWWWWWWWWWWWwO.....",
        ".....OWWWOOOWWWYYWWWOOOWWwO.....",
        ".....OWPPWWWWWYyyYWWWWWPPwO.....",
        ".....OWWWWWWWWWooWWWWWWWWwO.....",
        "......OWWWWWWWWRRWWWWWWWwO......",
        ".....OOWWWWWWWWWWWWWWWWWwOO.....",
        "....OWWWWWWWWWWWWWWWWWWWWWwO....",
        "...OWWWWWWWWWWWWWWWWWWWWWWWwO...",
        "..OWwWWWWWWWWWWWWWWWWWWWWWWwwO..",
        "..OWwWWWWWWWWWWWWWWWWWWWWWWwwO..",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OWwwWWWWWWWWWWWWWWWWWWWWWWwwwO.",
        ".OwwwOOWWWWWWWWWWWWWWWWWWwOOwwO.",
        "..OOO.OWWWWWWWWWWWWWWWWWwO.OOO..",
        "......OWWWWWWWWWWWWWWWWWwO......",
        "......OWWWWWWWWWWWWWWWWWwO......",
        ".......OWWWWWWWWWWWWWWWwO.......",
        "........OOWWWWWWWWWWWWOO........",
        "..........OOOOOOOOOOOO.........."
    };

    // 5. 귀여운 둥근 테 안경 오버레이 (32 x 34)
    // 눈(10..11, 20..21) 주변을 둥글게 감싸고 모서리를 비워 각지지 않고 가벼움 (브릿지 G 금테)
    private static final String[] OVERLAY_GLASSES = {
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "........ggggg......ggggg........",
        ".......gS....g....gS....g.......",
        ".......g.....gGGGGg.....g.......",
        ".......g.....g....g.....g.......",
        "........ggggg......ggggg........",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................"
    };

    // 6. 대학 졸업 검은 학사복 + 금색 스톨 (32 x 34)
    private static final String[] OVERLAY_GRAD_GOWN = {
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        ".....OOOOOYGWWWWWWWWGYOOOOO.....",
        "....OKKKKKYGWWWWWWWWGYKKKKKO....",
        "...OKKKKKKKYGWWWWWWGYKKKKKKKO...",
        "..OKKKKKKKKKYGWWWWGYKKKKKKKKKO..",
        "..OKKKKKKKKKKYGWWGYKKKKKKKKKKO..",
        ".OKKKKKKKkKKKKYGGYKKKKkKKKKKKKO.",
        ".OKKKKKKKkKKKKKYYKKKKKkKKKKKKKO.",
        ".OKKKKKKKkKKKKKYYKKKKKkKKKKKKKO.",
        ".OOKKOOKKKKKKKKYYKKKKKKKKOOKKOO.",
        "..OOO.OKKKKKKKKYYKKKKKKKO..OOO..",
        "......OKKKKKKKKYYKKKKKKKO.......",
        "......OKKKKKKKKKKKKKKKKKO.......",
        ".......OKKKKKKKKKKKKKKKO........",
        "........OOKKKKKKKKKKKOO.........",
        "..........OOOOOOOOOOOO..........",
        "................................",
        "................................",
        "................................",
        "................................"
    };

    // 7. 대학 졸업 사각 학사모 + 노란 술 (32 x 34)
    private static final String[] OVERLAY_GRAD_CAP = {
        "......OOOOOOOOOOOOOOOOOOOO......",
        ".....OKKKKKKKKKKKKKKKKKKKKO.....",
        "......OOOOOOKKKKKKKKOOOOOYO.....",
        "........OKKKKKKKKKKKO....OYO....",
        "........OOOOOOOOOOOOO.....OYO...",
        "..........................OYO...",
        "..........................OYO...",
        "...........................OO...",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................"
    };

    // 8. 졸업 논문용 파란 금촉 만년필 (32 x 34)
    private static final String[] OVERLAY_PEN = {
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "...........................OOO..",
        "..........................OYYsO.",
        ".........................OYYYO..",
        "........................OBsBYO..",
        ".......................OBBsBO...",
        "......................OBBBBO....",
        ".....................OBBBBO.....",
        "....................OYYBBO......",
        "...................OYYYBO.......",
        "..................OYYOOO........",
        "..................OOO...........",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................"
    };

    // 9. 직장인 네이비 정장 수트 + 흰 셔츠 + 빨간 넥타이 (32 x 34)
    private static final String[] OVERLAY_SUIT = {
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        ".....OOOOONNWWWWWWWWNNOOOOO.....",
        "....ONNNNNNNWWWRRWWWNNNNNNNO....",
        "...ONNNNNNNNWWWRRWWWNNNNNNNNO...",
        "..ONNNNNNNNNNWWRRWWNNNNNNNNNNO..",
        "..ONNNNNnNNNNsWRRWsNNNssNNNnnO..",
        ".ONNNNNnNNNNNWWRRWWNNNNnNNNNnnO.",
        ".ONNNNNnNNNNNNNRRNNNnNNNNNNnnnO.",
        ".ONNNNNnNNNNNNNRRNNNnNNNNNNnnnO.",
        ".ONnnOONNNNNNNNrrNNNNNNNNnOOnnO.",
        "..OOO.ONNNNNNNNrrNNNNNNnNO.OOO..",
        "......ONNNNNNNNNNNNNNNNNnO......",
        "......ONNNNNNNNNNNNNNNNNnO......",
        ".......ONNNNNNNNNNNNNNNnO.......",
        "........OONNNNNNNNNNNNNOO.......",
        "..........OOOOOOOOOOOO..........",
        "................................",
        "................................",
        "................................",
        "................................"
    };

    // 10. 휴양지 하와이안 셔츠 (32 x 34, 흰 오픈 칼라 + 열대 꽃무늬)
    private static final String[] OVERLAY_HAWAIIAN = {
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        ".....OOOOOTWWWWWWWWWWTOOOOO.....",
        "....OTTTTTTHWWWWWWWWHTTTTTTO....",
        "...OTTYTTTTTHWWWWWWHTTDTTTTTO...",
        "..OTTTTTTTTTTHWWWWHTTTDDTTTTTO..",
        "..OTTDTTTTTTTTWWWWTTTTTTYYtttO..",
        ".OTTTDDHHTTTTTTTTTTTTHHTTTTTttO.",
        ".OTTTTTTTTDTTTTTTTTTTTTTTTDtttO.",
        ".OTTTTTYYTTTTTTTTTTTHHTTTTTtttO.",
        ".OTttOOTTTTTTTTTTTTTTTTTTtOOttO.",
        "..OOO.OTTTTTTTTTTTTTTTTTtO.OOO..",
        "......OTTTTHHTTTTTTTTTTTtO......",
        "......OTTTTTTTTTDTTTTTTTtO......",
        ".......OTTTTTTTTTTTTTTTtO.......",
        "........OOTTTTTTTTTTTTOO........",
        "..........OOOOOOOOOOOO..........",
        "................................",
        "................................",
        "................................",
        "................................"
    };

    // 11. 휴양지 검은 선글라스 (32 x 34, 빛 반사 포함)
    private static final String[] OVERLAY_SUNGLASSES = {
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "........OOOOOO....OOOOOO........",
        ".......OKKsKKOOOOOOKKsKKO.......",
        ".......OKKKKKO....OKKKKKO.......",
        "........OOOOO......OOOOO........",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................"
    };

    // 12. 1장 방 러그 (40 x 11, 따뜻한 민속풍 픽셀 원형 러그)
    private static final String[] COTTAGE_RUG = {
        "........OOOOOOOOOOOOOOOOOOOOOOOO........",
        ".....OOORRRRRRGGGGGGGGGGGGRRRRRROOO.....",
        "...OORRRMMRRRRGGGGGGGGGGGGRRRRMMRRROO...",
        "..ORRMMMGGGGCCCCCCCCCCCCCCCCGGGGMMMRRO..",
        ".ORRRMMGGCCCCCCCCGGGGGGGGCCCCCCCCGGMRRO.",
        "ORRRRRRCCCCCCCCCCGGMMMMGGCCCCCCCCCCRRRRO",
        ".OrrrrrccccccccccggggggggccccccccccrrrO.",
        "..OOrrrcccggggccccccccccccccggggcccrrOO.",
        "....OOOrccMMMMggggggggggggggMMMMccrOO...",
        "......OOOOOOOOOOOOOOOOOOOOOOOOOOOOOO....",
        "........................................"
    };

    // 13. 5~6장 해변 비치 타월 (42 x 11)
    private static final String[] BEACH_TOWEL = {
        "..........................................",
        ".....OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO.....",
        "....OHHHHHHMMMMMMHHHHHHMMMMMMHHHHHHHHO....",
        "...OHHHHHHMMMMMMHHHHHHMMMMMMHHHHHHHMMO....",
        "..OTTTTTTMMMMMMTTTTTTMMMMMMTTTTTTTTMMO....",
        ".OOHHHHHHMMMMMMHHHHHHMMMMMMHHHHHHHHMMO....",
        "MOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOM.",
        "M.M.M.M.M.M.M.M.M.M.M.M.M.M.M.M.M.M.M.M...",
        "..........................................",
        "..........................................",
        ".........................................."
    };

    // 14. 입체 사다리꼴 금괴 스프라이트 (14 x 8, 번쩍이는 24K 면 분할)
    private static final String[] GOLD_INGOT = {
        "..OOOOOOOOOO..",
        ".OLLLLLLllggO.",
        ".OLLGGGGGGggO.",
        "OOGGGGGGGgggOO",
        "OGGGGGGGGddddO",
        "OggggggggddddO",
        "OddddddddddddO",
        ".OOOOOOOOOOOO."
    };
    private static final String GOLD_KEYS = "OLlGgds";
    private static final Color[] GOLD_COLORS = {
        new Color(74, 42, 18),
        new Color(255, 246, 158),
        new Color(252, 224, 92),
        new Color(246, 194, 44),
        new Color(216, 146, 22),
        new Color(156, 96, 14),
        Color.WHITE
    };

    // 15. 세로 띠지로 묶인 입체 지폐 다발 (18 x 11, 윗면 지폐 도안 + 옆면 겹친 지폐 결)
    private static final String[] CASH_STACK = {
        ".OOOOOOOOOOOOOOOO.",
        "OggggggWWWWggggggO",
        "OgLGGGLWWWWLGGGLgO",
        "OgLGLGLWWWWLGLGLgO",
        "OgLLLLLWWWWLLLLLgO",
        "OggggggWWWWggggggO",
        "OPPPPPPWWWWPPPPPdO",
        "OddddddWWWWddddddO",
        "OPPPPPPWWWWPPPPPdO",
        "OddddddWWWWddddddO",
        ".OOOOOOOOOOOOOOOO."
    };
    private static final String CASH_KEYS = "OgLGPWd";
    private static final Color[] CASH_COLORS = {
        PixelTheme.OUTLINE,
        new Color(72, 168, 86),
        new Color(166, 232, 160),
        new Color(48, 122, 62),
        new Color(238, 234, 214),
        new Color(252, 248, 232),
        new Color(44, 96, 56)
    };

    // 16. 날렵한 빨간 GT 슈퍼카 (48 x 19, 하이라이트/창문/스포일러/LED 헤드라이트/알로이 휠)
    private static final String[] SUPERCAR = {
        "................................................",
        "...............OOOOOOOOOOOOOOO..................",
        "............OOORRRRRRRRRRRRRRROOO...............",
        "..........OORRPPPPCCCCCCCCCCPPPPPROO............",
        ".........ORRPPCCCCGGGGGGGGGGCCCCCPPRRO..........",
        "..OOO...ORRRCCCCCCCCCCCCCCCCCCCCCCRRRROO........",
        "..ORRO.ORRRRRRRRRRRRRRRRRRRRRRRRRRRRRRRROOOO....",
        "...OROOORRRRPPPPPPPPPrrrrrrrrPPPPPPRRRRRRRRRRO..",
        "...ORRRRRRRRRRRRRRRRRKKKKKKKKRRRRRRRRRRRRRRYYYO.",
        "..ORRRRRrrrrrrrrrRRRRRRRRRRRRRRRRrrrrrrrrrrYYYO.",
        ".ORRRROOOKKKKKKKOORRRRRRRRRRRRRROOKKKKKKKOORRRO.",
        ".ORrROOKKKWWKKWKKOORRRRRRRRRRRROOKKKWWKKWKKOOrO.",
        "OrrROOKKKWKKKKKKWKOORRRRRRRRRROOKKKWKKKKKKWKOrrO",
        ".OOOOOKKKKWWKKWWKKO.OOOOOOOOOO..OKKKKWWKKWWKKOO.",
        "......OKKKKKKKKKKO...............OKKKKKKKKKKO...",
        ".......OKKKKKKKKO.................OKKKKKKKKO....",
        "........OOOOOOOO...................OOOOOOOO.....",
        "................................................",
        "................................................"
    };
    private static final String SUPERCAR_KEYS = "ORPprCGKWY";
    private static final Color[] SUPERCAR_COLORS = {
        PixelTheme.OUTLINE,
        new Color(224, 42, 42),
        new Color(252, 138, 132),
        new Color(255, 210, 200),
        new Color(152, 24, 28),
        new Color(48, 146, 202),
        new Color(172, 230, 255),
        new Color(38, 42, 52),
        new Color(196, 208, 224),
        new Color(255, 226, 94)
    };

    // 17. 휴양지 열대 야자수 (38 x 58, 휘어지는 목재 기둥과 풍성한 야자잎)
    private static final String[] PALM_TREE = {
        "...............OOOOOO.................",
        ".............OOLLLLLLOO...............",
        "............OLGGGGGGGGGO..............",
        ".....OOOO..OLGGGOOOOGGGGO....OOOOO....",
        "....OLLLLO.OGGGO....OGGGGOOOLLLLLLOO..",
        "..OOLGGGGLOGGGO......OGGGGGGGGGGGGGGO.",
        ".OLGGGGGGGGGGOO.....OOGGGGGGGGDDGGGGGO",
        ".OGGGGDDDGGGOOOOO..OOOLLGGGGDOOOODDGG.",
        "OGGGOO...OLLLLLLLOOLLLGGGGGOO....OOGGO",
        "OGGO.....OLGGGGGGGGGGGGGGGGGO.....OGGO",
        "OO......OLGGGGGGGGGGGGGGGGGO.......OO.",
        ".......OLGGGDDOOGGGGGGDDOGGGO.........",
        "......OLGGGDO..OGGGGGDO..OGGGO........",
        ".....OGGGDO....OCcCCcCO...ODDGO.......",
        "....OGGGOO.....OCcCOcCO.....OOGGO.....",
        "...OOGGO.......OCCCCCCOO.......OO.....",
        "...OO..........OOBBBBOO...............",
        "................OdBBBBO...............",
        "................OBBBbBO...............",
        "................ObbbbBO...............",
        "...............OdBBBBBO...............",
        "...............OBBBBBbO...............",
        "...............ObbbbbbO...............",
        "...............OdBBBBBO...............",
        "..............OdBBBBbO................",
        "..............OBBBBBBO................",
        "..............ObbbbbbO................",
        "..............OdBBBBBO................",
        ".............OdBBBBbO.................",
        ".............OBBBBBBO.................",
        ".............ObbbbbbO.................",
        ".............OdBBBBBO.................",
        "............OdBBBBbO..................",
        "............OBBBBBBO..................",
        "............ObbbbbbO..................",
        "............OdBBBBBO..................",
        "...........OdBBBBBbO..................",
        "...........OBBBBBBBBO.................",
        "...........ObbbbbbbbO.................",
        "...........OdBBBBBBBO.................",
        "..........OdBBBBBBbO..................",
        "..........OBBBBBBBBO..................",
        "..........ObbbbbbbbO..................",
        "..........OdBBBBBBBO..................",
        ".........OdBBBBBBbO...................",
        ".........OBBBBBBBBO...................",
        ".........ObbbbbbbbO...................",
        ".........OdBBBBBBBO...................",
        ".........OdBBBBBBbO...................",
        "........OdBBBBBBBBBO..................",
        "........OBBBBBBBBBbO..................",
        "........ObbbbbbbbbbO..................",
        "........OdBBBBBBBBBO..................",
        ".......OOdBBBBBBBBbOO.................",
        ".......OOBBBBBBBBBBOO.................",
        "........OOOOOOOOOOOO..................",
        "......................................",
        "......................................"
    };
    private static final String PALM_KEYS = "OBbLGCcDd";
    private static final Color[] PALM_COLORS = {
        PixelTheme.OUTLINE,
        new Color(164, 102, 52),
        new Color(118, 68, 32),
        new Color(110, 214, 100),
        new Color(60, 166, 78),
        new Color(100, 56, 30),
        new Color(142, 84, 46),
        new Color(35, 109, 54),
        new Color(196, 134, 74)
    };

    // 18. 1장 아늑한 방 화분 (16 x 20)
    private static final String[] POTTED_PLANT = {
        "......OOOO......",
        ".....OLLLLOO....",
        "...OOLGGGLLLO...",
        "..OLGGGGGGGGLO..",
        ".OLGGOOLLOGGGGO.",
        ".OGDO..OO..ODGO.",
        "..OO.OOddOO.OO..",
        "....OLGGGGGO....",
        "....OGDDDDDO....",
        ".....OOOOOO.....",
        "..OOOOOOOOOOOO..",
        ".OTTTTTTTTTTTtO.",
        ".OttttttttttttO.",
        "..OOOOOOOOOOOO..",
        "..OTTTTTTTTTtO..",
        "..OTTTTTTTTTtO..",
        "..OTTTTTTTTTtO..",
        "...OTTTTTTTtO...",
        "...OOOOOOOOOO...",
        "................"
    };

    // 19. 4장 오피스 몬스테라 대형 화분 (20 x 28)
    private static final String[] OFFICE_PLANT = {
        ".......OOOOOO.......",
        ".....OOLLLLLLOO.....",
        "....OLGGGGGGGGLO....",
        "..OOOGGDGGGGDDGOO...",
        ".OLLGGGGGGGGGGLLLO..",
        "OLGGGOOGGGGGOOGGGGO.",
        "OGDGO..OOGGO..ODGDO.",
        ".OOO..OLGGGGGO..OOO.",
        ".....OLGGDDGGLO.....",
        "....OGGDGGGGDGGO....",
        "....OGDOOggOODGO....",
        ".....OO..gg..OO.....",
        ".........gg.........",
        "....OOOOOOOOOOOO....",
        "...OSSSSSSSSSSSsO...",
        "...OSSSSSSSSSSssO...",
        "...OssssssssssssO...",
        "....OOOOOOOOOOOO....",
        "....OSSSSSSSSssO....",
        "....OSSSSSSSSssO....",
        "....OSSSSSSSSssO....",
        "....OSSSSSSSSssO....",
        ".....OSSSSSSssO.....",
        ".....OSSSSSSssO.....",
        ".....OssssssssO.....",
        "......OOOOOOOO......",
        "....................",
        "...................."
    };
    private static final String PLANT_KEYS = "OTtSsdDLGg";
    private static final Color[] PLANT_COLORS = {
        PixelTheme.OUTLINE,
        new Color(192, 112, 66),
        new Color(144, 78, 42),
        new Color(236, 232, 222),
        new Color(188, 182, 168),
        new Color(28, 86, 42),
        new Color(38, 112, 54),
        new Color(114, 206, 102),
        new Color(66, 158, 76),
        new Color(122, 82, 48)
    };

    public static BufferedImage getEgg(int crackLevel) {
        if (crackLevel == 1) {
            return PixelArt.getCached("egg32_1", EGG_CRACK1, BASE_KEYS, BASE_COLORS);
        }
        if (crackLevel == 2) {
            return PixelArt.getCached("egg32_2", EGG_CRACK2, BASE_KEYS, BASE_COLORS);
        }
        if (crackLevel >= 3) {
            return PixelArt.getCached("egg32_3", EGG_CRACK3, BASE_KEYS, BASE_COLORS);
        }
        return PixelArt.getCached("egg32_0", EGG, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getYellowChick(boolean sleeping) {
        if (sleeping) {
            return PixelArt.getCached("chick32_y_s", CHICK_SLEEP, BASE_KEYS, BASE_COLORS);
        }
        return PixelArt.getCached("chick32_y_o", CHICK_OPEN, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getWhiteChick(boolean sleeping) {
        if (sleeping) {
            return PixelArt.getCached("chick32_w_s", WHITE_CHICK_SLEEP, BASE_KEYS, BASE_COLORS);
        }
        return PixelArt.getCached("chick32_w_o", WHITE_CHICK_OPEN, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getRoosterBase(boolean sleeping) {
        if (sleeping) {
            return PixelArt.getCached("rooster32_s", ROOSTER_SLEEP, BASE_KEYS, BASE_COLORS);
        }
        return PixelArt.getCached("rooster32_o", ROOSTER_OPEN, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getRoosterSleepNestled() {
        return PixelArt.getCached("rooster32_sn", ROOSTER_SLEEP_NESTLED, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getGlassesOverlay() {
        return PixelArt.getCached("ov32_glasses", OVERLAY_GLASSES, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getGradGownOverlay() {
        return PixelArt.getCached("ov32_grad_gown", OVERLAY_GRAD_GOWN, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getGradCapOverlay() {
        return PixelArt.getCached("ov32_grad_cap", OVERLAY_GRAD_CAP, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getPenOverlay() {
        return PixelArt.getCached("ov32_pen", OVERLAY_PEN, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getSuitOverlay() {
        return PixelArt.getCached("ov32_suit", OVERLAY_SUIT, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getHawaiianOverlay() {
        return PixelArt.getCached("ov32_hawaiian", OVERLAY_HAWAIIAN, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getSunglassesOverlay() {
        return PixelArt.getCached("ov32_sunglasses", OVERLAY_SUNGLASSES, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getCottageRug() {
        return PixelArt.getCached("cottage_rug", COTTAGE_RUG, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getBeachTowel() {
        return PixelArt.getCached("beach_towel", BEACH_TOWEL, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getGoldIngot() {
        return PixelArt.getCached("gold_ingot", GOLD_INGOT, GOLD_KEYS, GOLD_COLORS);
    }

    public static BufferedImage getCashStack() {
        return PixelArt.getCached("cash_stack", CASH_STACK, CASH_KEYS, CASH_COLORS);
    }

    public static BufferedImage getSupercar() {
        return PixelArt.getCached("supercar_gt", SUPERCAR, SUPERCAR_KEYS, SUPERCAR_COLORS);
    }

    public static BufferedImage getPalmTree() {
        return PixelArt.getCached("palm_tree", PALM_TREE, PALM_KEYS, PALM_COLORS);
    }

    public static BufferedImage getPottedPlant() {
        return PixelArt.getCached("potted_plant", POTTED_PLANT, PLANT_KEYS, PLANT_COLORS);
    }

    // 20. 공부방 -> 졸업식 이동 버스 (56 x 24, 오른쪽 진행, 가운데 창문에 흰 닭 탑승)
    private static final String[] BUS_SPRITE = {
        "....OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO.........",
        "..OOCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCOOO......",
        ".OCYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYO.....",
        "OYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYOO...",
        "OYYOSSSSSSSOYYOSSSSSSSOYYOSSSSSSSOYYOSSSSSSSOYYOSSSSOO..",
        "OYYOSBBBBBSOYYOSBBBBBSOYYOSBBRRBSOYYOSBBBBBSOYYOSBBBBSO.",
        "OYYOSBBCBBSOYYOSBBBBBSOYYOSWKWKWSOYYOSBBCBBSOYYOSBCCBBSO",
        "OYYOSBBBBBSOYYOSBBBBBSOYYOSWWYYWSOYYOSBBBBBSOYYOSBBBCCSO",
        "OYYOSBBBBBSOYYOSBBBBBSOYYOSBWWWWBOYYOSBBBBBSOYYOSBBBBBSO",
        "OYYOSSSSSSSOYYOSSSSSSSOYYOSSSSSSSOYYOSSSSSSSOYYOSSSSSSSO",
        "OYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYO",
        "OTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTTO",
        "OttttttttttttttttttttttttttttttttttttttttttttttttttttttO",
        "ORROYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYLLO",
        "OrrOYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYYLLO",
        "OyyYYYYYYOOOOOOOYYYYYYYYYYYYYYYYYYYYYYYYYOOOOOOOYYYYYYyO",
        "OyyyyyyyOKKKKKKKOyyyyyyyyyyyyyyyyyyyyyyyOKKKKKKKOyyyyyyO",
        "OrrrrrOOKKKrrKKKOOyyyyyyyyyyyyyyyyyyyyyOOKKKrrKKKOOrrrrO",
        ".OOOO.OKKKrrrrKKKO.OOOOOOOOOOOOOOOOOOO.OKKKrrrrKKKO.OOO.",
        "......OKKKKrrKKKKO.....................OKKKKrrKKKKO.....",
        ".......OKKKKKKKKO.......................OKKKKKKKKO......",
        "........OOOOOOOO.........................OOOOOOOO.......",
        "........................................................",
        "........................................................"
    };
    private static final String BUS_KEYS = "OYyCTtWKLBRrS";
    private static final Color[] BUS_COLORS = {
        PixelTheme.OUTLINE,
        new Color(248, 198, 62),
        new Color(214, 152, 34),
        new Color(252, 242, 214),
        new Color(52, 168, 152),
        new Color(34, 122, 110),
        new Color(255, 252, 245),
        new Color(38, 42, 52),
        new Color(255, 232, 118),
        new Color(142, 206, 238),
        new Color(226, 62, 58),
        new Color(188, 200, 214),
        new Color(98, 134, 168)
    };

    // 21. 졸업식 -> 회사 출근 지하철 전동차 (72 x 24, 오른쪽 진행, 중앙 창문에 흰 닭 탑승)
    private static final String[] SUBWAY_SPRITE = {
        "....OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO..........",
        "..OOCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCOO........",
        ".OCMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMOO......",
        "OMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMOO....",
        "OMMOSKKKKKSOMMOSKKKKKSOMMOSKKKKKSOMMOSKKKKKSOMMOSKKKKKSOMMOSKKKKKSSOO...",
        "OMMOSLLLLLSOMMOSLLRRSOOMMOSLLLLLSOMMOSLLRRSOOMMOSLLLLLSOMMOSLLLLLSSSMO..",
        "OMMOSLCCCMSOMMOSWKWKWSOMMOSLLLLLSOMMOSWKWKWSOMMOSLCCCMSOMMOSLLCCCCSSMO..",
        "OMMOSLLLLLSOMMOSWWLLWSOMMOSLLLLLSOMMOSWWLLWSOMMOSLLLLLSOMMOSLLLLLLSSMO..",
        "OMMOSLLLLLSOMMOSWWWWWOOMMOSLLLLLSOMMOSWWWWWOOMMOSLLLLLSOMMOSLLLLLLSSMO..",
        "OMMOSKKKKKSOMMOSKKKKKSOMMOSKKKKKSOMMOSKKKKKSOMMOSKKKKKSOMMOSKKKKKSSSMO..",
        "OMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMMO..",
        "OBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBO..",
        "ObbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbO..",
        "ORRMMMMMmMMMMMMMMMMmMMMMMMMMMMMMMmMMMMMMMMMMMMMmMMMMMMMMMMMMMMMMMMMLLO..",
        "OmmMMMMMmMMMMMMMMMMmMMMMMMMMMMMMMmMMMMMMMMMMMMMmMMMMMMMMMMMMMMMMMMMLLO..",
        "OmmmmmmOOOOOOOOOmmmmmmOOOOOOOOOmmmmmmOOOOOOOOOmmmmmmOOOOOOOOOmmmmmmmmmOO",
        ".OOOOOOKKKKKKKKOOOOOOOOOOOOOOOOKKKKKKKKOOOOOOOOOOOOOOKKKKKKKKOOOOOOO....",
        "......OKKrrrKKKO..............OKKrrrKKKO............OKKrrrKKKO..........",
        ".......OKKKKKKO................OKKKKKKO..............OKKKKKKO...........",
        "........OOOOOO..................OOOOOO................OOOOOO............",
        "........................................................................",
        "........................................................................",
        "........................................................................",
        "........................................................................"
    };
    private static final String SUBWAY_KEYS = "OMmCBbWKLRSr";
    private static final Color[] SUBWAY_COLORS = {
        PixelTheme.OUTLINE,
        new Color(224, 232, 240),
        new Color(172, 184, 200),
        new Color(248, 250, 255),
        new Color(44, 118, 210),
        new Color(28, 82, 158),
        new Color(255, 252, 245),
        new Color(38, 42, 52),
        new Color(255, 234, 138),
        new Color(226, 62, 58),
        new Color(82, 98, 122),
        new Color(188, 200, 214)
    };

    // 22. 옆모습 의상·소품 오버레이 (오른쪽 방향 기준 32 x 34)
    private static final String[] OVERLAY_SIDE_GLASSES = {
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "..................gggg..........",
        "............ggggggS...g.........",
        ".................g....g.........",
        "..................gggg..........",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................"
    };

    private static final String[] OVERLAY_SIDE_SUNGLASSES = {
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        ".................OOOOOO.........",
        "...........OOOOOOKKsKKO.........",
        ".................OKKKKO.........",
        "..................OOOO..........",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................"
    };

    private static final String[] OVERLAY_SIDE_GRAD_GOWN = {
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "........OOKKKKKKKKKYYGOO........",
        ".......OKKKKKKKKKKKKYYGOO.......",
        "......OKKKKKKKKKKKKKKYYGKKKO....",
        "......OKKKKKOOKKKKKKOYGKKKKO....",
        "......OKKKKOKKKKKKKKKOYGKKKKO...",
        "......OKKKKOKKKkkKKKKOYGKKKKO...",
        "......OKKKKOKKKkkkKKKOYGKKKKO...",
        "......OKKKKOKKKKkkkKKOYGKKKKO...",
        "......OKKKKKOOkkkkkOOYGKKKKO....",
        ".......OKKKKKKKOOOOOYGKKKO......",
        ".......OKKKKKKKKKKKKYGKKKO......",
        "........OKKKKKKKKKKKYGKKO.......",
        ".........OKKKKKKKKKKYGKO........",
        "..........OOKKKKKKKKYOO.........",
        "............OOOOOOOOOO..........",
        "................................",
        "................................",
        "................................",
        "................................"
    };

    private static final String[] OVERLAY_SIDE_GRAD_CAP = {
        "......OOOOOOOOOOOOOOOOOOOOOO....",
        ".....OKKKKKKKKKKKKKKKKKKKKKKO...",
        ".....OYOOOOOKKKKKKKKKKOOOOOO....",
        ".....OYO..OKKKKKKKKKKKO.........",
        ".....OYO..OOOOOOOOOOOOO.........",
        ".....OYO........................",
        ".....OYO........................",
        "......OO........................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................"
    };

    private static final String[] OVERLAY_SIDE_PEN = {
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "...........................OOO..",
        "..........................OYYsO.",
        ".........................OYYYO..",
        "........................OBsBYO..",
        ".......................OBBsBO...",
        "......................OBBBBO....",
        ".....................OBBBBO.....",
        "....................OYYBBO......",
        "...................OYYYBO.......",
        "..................OYYOOO........",
        "..................OOO...........",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................"
    };

    private static final String[] OVERLAY_SIDE_SUIT = {
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "........OONNNNNNNNNWWRRO........",
        ".......ONNNNNNNNNNNNWWRRO.......",
        "......ONNNNNNNNNNNNNNWRRNNNO....",
        "......ONNNNNOONNNNNNOWRRNNNO....",
        "......ONNNNONNNNNNNNOWrRNNNNO...",
        "......ONNNNONNNnnNNNOWrRNNNNO...",
        "......ONNNNONNNnnnNNNOWrNNNNO...",
        "......ONNNNONNNNnnnNNONNNNnNO...",
        "......ONNNNNOOnnnnnOONNNNNnO....",
        ".......ONNNNNNNOOOOONNNNNnO.....",
        ".......ONNNNNNNNNNNNNNNNnO......",
        "........ONNNNNNNNNNNNNNnO.......",
        ".........ONNNNNNNNNNNNnO........",
        "..........OONNNNNNNNNNOO........",
        "............OOOOOOOOOO..........",
        "................................",
        "................................",
        "................................",
        "................................"
    };

    private static final String[] OVERLAY_SIDE_HAWAIIAN = {
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "................................",
        "........OOTTTTTTTTTWWWHO........",
        ".......OTTTTTTTTTTTTWWHHO.......",
        "......OTTTYYTTTTTTTTWWHtTTTO....",
        "......OTTTTTOOTTTTTTOWHtTTTO....",
        "......OTTTOTTTTTTTTTOTttTTTTO...",
        "......OTTTOTTTttTTTTOttttTTTO...",
        "......OTTTOTTTtttTTTOHHttTTTO...",
        "......OTTTOTTTTttDDTOYYtttTTO...",
        "......OTTTTTOOtttttOOttttttO....",
        ".......OTTTTTTTOOOOOTtttO.......",
        ".......OTTTTTYYTTTTTTTTtO.......",
        "........OTTTTTHHTTTTTTtO........",
        ".........OTTTTTTTTTTTtO.........",
        "..........OOTTTTTTTTOO..........",
        "............OOOOOOOOOO..........",
        "................................",
        "................................",
        "................................",
        "................................"
    };

    public static BufferedImage getRoosterWalk(int stepFrame) {
        int m = stepFrame % 4;
        if (m < 0) {
            m = m + 4;
        }
        if (m == 1) {
            return PixelArt.getCached("rooster32_wl", ROOSTER_WALK_L, BASE_KEYS, BASE_COLORS);
        }
        if (m == 3) {
            return PixelArt.getCached("rooster32_wr", ROOSTER_WALK_R, BASE_KEYS, BASE_COLORS);
        }
        return getRoosterBase(false);
    }

    public static BufferedImage getRoosterSideWalk(int stepFrame, boolean faceRight) {
        int m = stepFrame % 4;
        if (m < 0) {
            m = m + 4;
        }
        String key;
        String[] rows;
        if (m == 1) {
            key = "rooster32_sw1";
            rows = ROOSTER_SIDE_WALK_1;
        } else if (m == 3) {
            key = "rooster32_sw2";
            rows = ROOSTER_SIDE_WALK_2;
        } else {
            key = "rooster32_ss";
            rows = ROOSTER_SIDE_STAND;
        }
        BufferedImage img = PixelArt.getCached(key, rows, BASE_KEYS, BASE_COLORS);
        if (faceRight) {
            return img;
        }
        return PixelArt.getCachedFlipped(key + "_l", img);
    }

    private static BufferedImage getSideOverlay(String key, String[] rows, boolean faceRight) {
        BufferedImage img = PixelArt.getCached(key, rows, BASE_KEYS, BASE_COLORS);
        if (faceRight) {
            return img;
        }
        return PixelArt.getCachedFlipped(key + "_l", img);
    }

    public static BufferedImage getSideGlassesOverlay(boolean faceRight) {
        return getSideOverlay("ov32_s_glasses", OVERLAY_SIDE_GLASSES, faceRight);
    }

    public static BufferedImage getSideSunglassesOverlay(boolean faceRight) {
        return getSideOverlay("ov32_s_sunglasses", OVERLAY_SIDE_SUNGLASSES, faceRight);
    }

    public static BufferedImage getSideGradGownOverlay(boolean faceRight) {
        return getSideOverlay("ov32_s_grad_gown", OVERLAY_SIDE_GRAD_GOWN, faceRight);
    }

    public static BufferedImage getSideGradCapOverlay(boolean faceRight) {
        return getSideOverlay("ov32_s_grad_cap", OVERLAY_SIDE_GRAD_CAP, faceRight);
    }

    public static BufferedImage getSidePenOverlay(boolean faceRight) {
        return getSideOverlay("ov32_s_pen", OVERLAY_SIDE_PEN, faceRight);
    }

    public static BufferedImage getSideSuitOverlay(boolean faceRight) {
        return getSideOverlay("ov32_s_suit", OVERLAY_SIDE_SUIT, faceRight);
    }

    public static BufferedImage getSideHawaiianOverlay(boolean faceRight) {
        return getSideOverlay("ov32_s_hawaiian", OVERLAY_SIDE_HAWAIIAN, faceRight);
    }

    public static BufferedImage getBusSprite() {
        return PixelArt.getCached("bus_sprite", BUS_SPRITE, BUS_KEYS, BUS_COLORS);
    }

    public static BufferedImage getSubwaySprite() {
        return PixelArt.getCached("subway_sprite", SUBWAY_SPRITE, SUBWAY_KEYS, SUBWAY_COLORS);
    }

    // 23. 휴양지 빈 선베드 & 하와이안 수탉 낮잠 선베드 (36 x 22)
    private static final String[] SUNBED_EMPTY = {
        "....................................",
        "....................................",
        "....................................",
        "....................................",
        "....................................",
        "....................................",
        ".OOO................................",
        "OBbBOOOOO...........................",
        "OBBBOOOOOO..........................",
        ".OBBBOOWWWO.........................",
        ".OBBBOWWWWWO........................",
        "..OBBOWWWWWHOOOOOOOO................",
        "..OBBBOHHHHWWWWWWWWWOOOOOOOOOOOOOO..",
        "...OBBBOHHHHWWWWHHHHHWWWWWHHHHHHHHO.",
        "...OBBBBOhhhWWWWwhhhhWWWWWwhhhhhhhO.",
        "....OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO.",
        "....OBBBBBBBBBBBBBBBBBBBBBBBBBBBBBO.",
        "....ObbbbbbbbbbbbbbbbbbbbbbbbbbbbOO.",
        ".....OOOOOOOOOOOOOOOOOOOOOOOOOOOOO..",
        "......OBbO....................OBbO..",
        "......ObbO....................ObbO..",
        "......OOOO....................OOOO.."
    };

    private static final String[] SUNBED_ROOSTER = {
        "....................................",
        "....................................",
        "....................................",
        "......OOOO..........................",
        ".....ORRRROOOOO.....................",
        ".....ORRROWWWWWO....................",
        ".OOOOWWWOKKKKsKWO...................",
        "OBbBOWWWOKKKKKKKO...................",
        "OBBBOWWWOOKKKKOWOOooO...............",
        ".OBBBOOWWWPPWWWRROOOO...............",
        ".OBBBOWWWOOOOOTTTTTTTTTTTOOO........",
        "..OBBOWWWOOTTTTHTTTTyyTTTTTTOO......",
        "..OBBBOHHOTTTTTTTTTHHTTTTTTTTTOOO...",
        "...OBBBOHOTTTTTTTTTTTTTTTTTTTTOyoO..",
        "...OBBBBOhhOTtttttttttttttttttOOoO..",
        "....OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO.",
        "....OBBBBBBBBBBBBBBBBBBBBBBBBBBBBBO.",
        "....ObbbbbbbbbbbbbbbbbbbbbbbbbbbbOO.",
        ".....OOOOOOOOOOOOOOOOOOOOOOOOOOOOO..",
        "......OBbO....................OBbO..",
        "......ObbO....................ObbO..",
        "......OOOO....................OOOO.."
    };

    private static final String SUNBED_KEYS = "OBbWwHhTtyoRKPs";
    private static final Color[] SUNBED_COLORS = {
        PixelTheme.OUTLINE,
        new Color(176, 108, 58),
        new Color(122, 68, 34),
        new Color(255, 252, 245),
        new Color(224, 216, 204),
        new Color(242, 102, 92),
        new Color(196, 66, 60),
        new Color(48, 184, 168),
        new Color(30, 132, 120),
        new Color(255, 214, 70),
        new Color(224, 126, 32),
        new Color(224, 56, 56),
        new Color(34, 34, 42),
        new Color(252, 166, 174),
        Color.WHITE
    };

    public static BufferedImage getRoosterHappy() {
        return PixelArt.getCached("rooster32_happy", ROOSTER_HAPPY, BASE_KEYS, BASE_COLORS);
    }

    public static BufferedImage getSunbedEmpty() {
        return PixelArt.getCached("sunbed_empty", SUNBED_EMPTY, SUNBED_KEYS, SUNBED_COLORS);
    }

    public static BufferedImage getSunbedRooster() {
        return PixelArt.getCached("sunbed_rooster", SUNBED_ROOSTER, SUNBED_KEYS, SUNBED_COLORS);
    }

    public static BufferedImage getOfficePlant() {
        return PixelArt.getCached("office_plant", OFFICE_PLANT, PLANT_KEYS, PLANT_COLORS);
    }
}
