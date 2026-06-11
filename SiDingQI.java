import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class SiDingQI {

    private static final int EMPTY = 0;
    private static final int PLAYER = 1;
    private static final int AI = 2;
    private static final int SIZE = 4;
    private static final int MAX_DEPTH = 8;
    private static final long TIME_LIMIT_MS = 1800L;
    private static final long TIME_CHECK_INTERVAL = 50000L;

    private static final int[][] POSITION_WEIGHT = {
        { 3, 4, 4, 3 },
        { 4, 6, 6, 4 },
        { 4, 6, 6, 4 },
        { 3, 4, 4, 3 }
    };

    private static final int PIECE_WEIGHT = 1000;
    private static final int POS_WEIGHT = 10;
    private static final int THREAT_WEIGHT = 150;
    private static final int CONTROL_WEIGHT = 50;
    private static final int MOBILITY_WEIGHT = 20;

    private long startTime;
    private boolean timeUp;
    private int[] bestMoveGlobal;
    private int bestScoreGlobal;
    private long nodeCount;
    private int maxDepthReached;
    private int[][] dirs4 = { {-1, 0}, {1, 0}, {0, -1}, {0, 1} };
    private int[][] dirs2 = { {0, 1}, {1, 0} };

    public int[] findBestMove(int[][] board) {
        startTime = System.currentTimeMillis();
        timeUp = false;
        nodeCount = 0;
        maxDepthReached = 0;
        bestMoveGlobal = null;
        bestScoreGlobal = Integer.MIN_VALUE;

        int[][] workBoard = cloneBoard(board);

        List<int[]> rootMoves = getLegalMoves(workBoard, AI);
        if (rootMoves.isEmpty()) {
            return null;
        }

        orderByHeuristicFast(rootMoves, workBoard, AI);

        for (int depth = 1; depth <= MAX_DEPTH; depth++) {
            int[] currentBest = null;
            int currentBestScore = Integer.MIN_VALUE;

            for (int[] move : rootMoves) {
                if (timeUp) break;

                int[][] newBoard = cloneBoard(workBoard);
                applyMove(newBoard, move, AI);

                int score = minimaxAlphaBeta(
                    newBoard, depth - 1,
                    Integer.MIN_VALUE, Integer.MAX_VALUE,
                    false
                );

                if (timeUp) break;

                if (score > currentBestScore) {
                    currentBestScore = score;
                    currentBest = move;
                }
            }

            if (!timeUp && currentBest != null) {
                bestMoveGlobal = currentBest;
                bestScoreGlobal = currentBestScore;
                maxDepthReached = depth;

                int idx = rootMoves.indexOf(currentBest);
                if (idx > 0) {
                    rootMoves.remove(idx);
                    rootMoves.add(0, currentBest);
                }
            } else {
                break;
            }

            long elapsed = System.currentTimeMillis() - startTime;
            if (elapsed > TIME_LIMIT_MS * 0.6) {
                break;
            }
        }

        if (bestMoveGlobal == null) {
            bestMoveGlobal = rootMoves.get(0);
        }

        return bestMoveGlobal;
    }

    public int getMaxDepthReached() {
        return maxDepthReached;
    }

    public long getNodeCount() {
        return nodeCount;
    }

    private int minimaxAlphaBeta(int[][] board, int depth, int alpha, int beta, boolean isMaximizing) {
        nodeCount++;
        if ((nodeCount & 0xFFFF) == 0) {
            if (System.currentTimeMillis() - startTime > TIME_LIMIT_MS) {
                timeUp = true;
                return evaluate(board);
            }
        }

        if (depth == 0 || isGameOver(board)) {
            return evaluate(board);
        }

        int player = isMaximizing ? AI : PLAYER;
        List<int[]> moves = getLegalMoves(board, player);

        if (moves.isEmpty()) {
            return evaluate(board);
        }

        if (isMaximizing) {
            int maxEval = Integer.MIN_VALUE;
            for (int[] move : moves) {
                int[][] newBoard = cloneBoard(board);
                applyMove(newBoard, move, AI);
                int eval = minimaxAlphaBeta(newBoard, depth - 1, alpha, beta, false);
                if (eval > maxEval) {
                    maxEval = eval;
                    if (eval > alpha) alpha = eval;
                }
                if (beta <= alpha) break;
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (int[] move : moves) {
                int[][] newBoard = cloneBoard(board);
                applyMove(newBoard, move, PLAYER);
                int eval = minimaxAlphaBeta(newBoard, depth - 1, alpha, beta, true);
                if (eval < minEval) {
                    minEval = eval;
                    if (eval < beta) beta = eval;
                }
                if (beta <= alpha) break;
            }
            return minEval;
        }
    }

    private int evaluate(int[][] board) {
        int aiCount = countPieces(board, AI);
        int playerCount = countPieces(board, PLAYER);

        if (playerCount <= 1) return 100000;
        if (aiCount <= 1) return -100000;

        int pieceScore = (aiCount - playerCount) * PIECE_WEIGHT;

        int posScore = 0;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (board[r][c] == AI) {
                    posScore += POSITION_WEIGHT[r][c];
                } else if (board[r][c] == PLAYER) {
                    posScore -= POSITION_WEIGHT[r][c];
                }
            }
        }
        posScore *= POS_WEIGHT;

        int aiThreats = countThreats(board, AI);
        int playerThreats = countThreats(board, PLAYER);
        int threatScore = (aiThreats - playerThreats) * THREAT_WEIGHT;

        int aiControl = countControl(board, AI);
        int playerControl = countControl(board, PLAYER);
        int controlScore = (aiControl - playerControl) * CONTROL_WEIGHT;

        int aiMobility = getLegalMoves(board, AI).size();
        int playerMobility = getLegalMoves(board, PLAYER).size();
        int mobilityScore = (aiMobility - playerMobility) * MOBILITY_WEIGHT;

        return pieceScore + posScore + threatScore + controlScore + mobilityScore;
    }

    private int countThreats(int[][] board, int player) {
        int threats = 0;
        int opponent = (player == AI) ? PLAYER : AI;

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (board[r][c] == player) {
                    for (int[] d : dirs4) {
                        int nr = r + d[0], nc = c + d[1];
                        if (isValid(nr, nc) && board[nr][nc] == EMPTY) {
                            if (wouldCreateThreat(board, r, c, nr, nc, player, opponent)) {
                                threats++;
                            }
                        }
                    }
                }
            }
        }
        return threats;
    }

    private boolean wouldCreateThreat(int[][] board, int fr, int fc, int tr, int tc, int player, int opponent) {
        for (int[] d : dirs2) {
            int dr = d[0], dc = d[1];
            int r1 = tr + dr, c1 = tc + dc;
            int r2 = tr - dr, c2 = tc - dc;

            if (isValid(r1, c1) && isValid(r2, c2)) {
                int v1 = board[r1][c1];
                int v2 = board[r2][c2];
                if (r1 == fr && c1 == fc) v1 = EMPTY;
                if (r2 == fr && c2 == fc) v2 = EMPTY;

                int total = 0;
                for (int i = 0; i < 4; i++) {
                    int rr = tr - dr + i * dr;
                    int cc = tc - dc + i * dc;
                    if (!isValid(rr, cc)) continue;
                    int v = board[rr][cc];
                    if (rr == fr && cc == fc) v = EMPTY;
                    if (rr == tr && cc == tc) v = player;
                    if (v != EMPTY) total++;
                }

                if (total == 3 && ((v1 == player && v2 == opponent) || (v1 == opponent && v2 == player))) {
                    return true;
                }
            }
        }
        return false;
    }

    private int countControl(int[][] board, int player) {
        int control = 0;

        for (int r = 0; r < SIZE; r++) {
            int playerCount = 0, oppCount = 0;
            for (int c = 0; c < SIZE; c++) {
                if (board[r][c] == player) playerCount++;
                else if (board[r][c] != EMPTY) oppCount++;
            }
            if (playerCount > 0 && oppCount == 0) control += 2;
            else if (playerCount > oppCount) control += 1;
        }

        for (int c = 0; c < SIZE; c++) {
            int playerCount = 0, oppCount = 0;
            for (int r = 0; r < SIZE; r++) {
                if (board[r][c] == player) playerCount++;
                else if (board[r][c] != EMPTY) oppCount++;
            }
            if (playerCount > 0 && oppCount == 0) control += 2;
            else if (playerCount > oppCount) control += 1;
        }

        return control;
    }

    private List<int[]> getLegalMoves(int[][] board, int player) {
        List<int[]> moves = new ArrayList<>();

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (board[r][c] == player) {
                    for (int[] d : dirs4) {
                        int nr = r + d[0], nc = c + d[1];
                        if (isValid(nr, nc) && board[nr][nc] == EMPTY) {
                            moves.add(new int[] { r, c, nr, nc });
                        }
                    }
                }
            }
        }
        return moves;
    }

    private void applyMove(int[][] board, int[] move, int player) {
        int fr = move[0], fc = move[1], tr = move[2], tc = move[3];
        board[fr][fc] = EMPTY;
        board[tr][tc] = player;
        checkAndApplyCaptures(board, tr, tc, player);
    }

    private void checkAndApplyCaptures(int[][] board, int r, int c, int player) {
        int opponent = (player == AI) ? PLAYER : AI;

        for (int[] d : dirs2) {
            int dr = d[0], dc = d[1];

            int r1 = r + dr, c1 = c + dc;
            int r2 = r + 2 * dr, c2 = c + 2 * dc;
            if (isValid(r2, c2)) {
                int total = countLine(board, r, c, dr, dc, 4);
                if (total == 3) {
                    if (board[r1][c1] == opponent && board[r2][c2] == player) {
                        board[r1][c1] = EMPTY;
                    }
                }
            }

            r1 = r - dr; c1 = c - dc;
            r2 = r - 2 * dr; c2 = c - 2 * dc;
            if (isValid(r2, c2)) {
                int total = countLine(board, r, c, -dr, -dc, 4);
                if (total == 3) {
                    if (board[r1][c1] == opponent && board[r2][c2] == player) {
                        board[r1][c1] = EMPTY;
                    }
                }
            }
        }
    }

    private int countLine(int[][] board, int r, int c, int dr, int dc, int len) {
        int count = 0;
        for (int i = 0; i < len; i++) {
            int nr = r - dr + i * dr;
            int nc = c - dc + i * dc;
            if (isValid(nr, nc) && board[nr][nc] != EMPTY) {
                count++;
            }
        }
        return count;
    }

    private void orderByHeuristicFast(List<int[]> moves, int[][] board, int player) {
        final int opponent = (player == AI) ? PLAYER : AI;
        Collections.sort(moves, new Comparator<int[]>() {
            @Override
            public int compare(int[] m1, int[] m2) {
                int s1 = evalMoveFast(m1, board, player, opponent);
                int s2 = evalMoveFast(m2, board, player, opponent);
                return Integer.compare(s2, s1);
            }
        });
    }

    private int evalMoveFast(int[] move, int[][] board, int player, int opponent) {
        int score = 0;
        int fr = move[0], fc = move[1], tr = move[2], tc = move[3];

        if (wouldCreateThreat(board, fr, fc, tr, tc, player, opponent)) {
            score += 500;
        }

        int oppSaved = 0;
        for (int[] d : dirs4) {
            int nr = fr + d[0], nc = fc + d[1];
            if (isValid(nr, nc) && board[nr][nc] == opponent) {
                for (int[] d2 : dirs4) {
                    int nnr = nr + d2[0], nnc = nc + d2[1];
                    if (isValid(nnr, nnc) && board[nnr][nnc] == opponent &&
                        (nnr != fr || nnc != fc)) {
                        oppSaved++;
                        break;
                    }
                }
            }
        }
        score += oppSaved * 100;

        score += POSITION_WEIGHT[tr][tc] * 10;

        for (int[] d : dirs4) {
            int nr = tr + d[0], nc = tc + d[1];
            if (isValid(nr, nc) && board[nr][nc] == opponent) {
                score += 20;
            }
        }

        int distToOpp = 100;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (board[r][c] == opponent) {
                    int dist = Math.abs(tr - r) + Math.abs(tc - c);
                    if (dist < distToOpp) distToOpp = dist;
                }
            }
        }
        score -= distToOpp * 5;

        return score;
    }

    private int countPieces(int[][] board, int player) {
        int count = 0;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (board[r][c] == player) count++;
            }
        }
        return count;
    }

    private boolean isGameOver(int[][] board) {
        int aiCount = countPieces(board, AI);
        int playerCount = countPieces(board, PLAYER);
        return aiCount <= 1 || playerCount <= 1;
    }

    private boolean isValid(int r, int c) {
        return r >= 0 && r < SIZE && c >= 0 && c < SIZE;
    }

    private int[][] cloneBoard(int[][] board) {
        int[][] copy = new int[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            System.arraycopy(board[r], 0, copy[r], 0, SIZE);
        }
        return copy;
    }

    public static void main(String[] args) {
        int[][][] testBoards = {
            {
                { 1, 1, 1, 1 },
                { 0, 0, 0, 0 },
                { 0, 0, 0, 0 },
                { 2, 2, 2, 2 }
            },
            {
                { 1, 0, 1, 1 },
                { 0, 1, 0, 0 },
                { 0, 2, 2, 0 },
                { 2, 0, 0, 2 }
            },
            {
                { 1, 0, 0, 1 },
                { 0, 1, 2, 0 },
                { 0, 2, 1, 0 },
                { 2, 0, 0, 2 }
            },
            {
                { 0, 1, 1, 0 },
                { 1, 2, 2, 0 },
                { 0, 2, 1, 1 },
                { 2, 0, 0, 2 }
            }
        };

        String[] testNames = {
            "Initial position",
            "Mid game 1",
            "Mid game 2",
            "End game"
        };

        long totalTime = 0;
        int minDepth = Integer.MAX_VALUE;
        int failedTests = 0;

        for (int i = 0; i < testBoards.length; i++) {
            System.out.println("\n=== Test " + (i+1) + ": " + testNames[i] + " ===");
            printBoard(testBoards[i]);

            SiDingQI ai = new SiDingQI();
            long start = System.currentTimeMillis();
            int[] bestMove = ai.findBestMove(testBoards[i]);
            long time = System.currentTimeMillis() - start;

            if (bestMove != null) {
                System.out.println("Best move: (" + bestMove[0] + "," + bestMove[1] +
                                   ") -> (" + bestMove[2] + "," + bestMove[3] + ")");
            } else {
                System.out.println("No valid moves!");
            }
            System.out.println("Time: " + time + "ms");
            System.out.println("Depth reached: " + ai.getMaxDepthReached());
            System.out.println("Nodes searched: " + ai.getNodeCount());

            totalTime += time;
            if (ai.getMaxDepthReached() < minDepth) {
                minDepth = ai.getMaxDepthReached();
            }
            if (ai.getMaxDepthReached() < 6 || time > 2000) {
                failedTests++;
                System.out.println("WARNING: Failed to meet requirements!");
            }
        }

        System.out.println("\n=== Summary ===");
        System.out.println("Total time: " + totalTime + "ms");
        System.out.println("Average time: " + (totalTime / testBoards.length) + "ms");
        System.out.println("Minimum depth reached: " + minDepth);
        System.out.println("Failed tests: " + failedTests + "/" + testBoards.length);
        System.out.println("All tests passed: " + (failedTests == 0 ? "YES" : "NO"));
    }

    private static void printBoard(int[][] board) {
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                System.out.print(board[r][c] + " ");
            }
            System.out.println();
        }
    }
}
