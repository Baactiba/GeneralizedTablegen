package GeneralizedTablegen;
import java.io.*;
import java.util.*;

public class Solver
{
    public static final int MODE = 1; // 1 = 3x3
    public static void main (String[] args) throws IOException {

        solveAll(156);

        Layer hi = new Layer(new File(Generate.FILE_PREFIX + "2.txt"));
        System.out.println(hi);

    }
    public static void solveAll(int start) throws IOException {

        Layer topL = new Layer(new File(Generate.FILE_PREFIX + start + ".txt"));
        Layer m1L = new Layer(new File(Generate.FILE_PREFIX + start + ".txt"));
        Layer m2L = new Layer(new File(Generate.FILE_PREFIX + start + ".txt"));
        Board[] top = new Board[topL.layer.length];
        Board[] m1 = new Board[m1L.layer.length];
        Board[] m2 = new Board[m2L.layer.length];
        fill(top, topL);
        fill(m1, m1L);
        fill(m2, m2L);

        for (; start >= 0; start--) {

            for (Board b : top) {
                b.finalizeSuccessRate();
            }

            solve(m1, top, 1);
            solve(m2, top, 2);
            Layer out = new Layer(top);
            out.print(new File(Generate.FILE_PREFIX + start + ".txt"));

            top = m1;
            m1 = m2;

            if (start == 4) {
                for (Board b : top) {
                    b.finalizeSuccessRate();
                }
                break;
            }

            m2L = new Layer(new File(Generate.FILE_PREFIX + (start - 3) + ".txt"));
            m2 = new Board[m2L.layer.length];
            fill(m2, m2L);
            Everything.stuffs.setText("Solved " + start);
            Everything.stuffs.setCaretPosition(Everything.stuffs.getDocument().getLength());
        }
        solve(top, m1, 1);
        solve(top, m2, 2);
        for (Board b : m1) {
            b.finalizeSuccessRate();
        }
        solve(m1, m2, 1);
        for (Board b : m2) {
            b.finalizeSuccessRate();
        }
        Layer out = new Layer(m1);
        out.print(new File(Generate.FILE_PREFIX + "3.txt"));
        out = new Layer(m2);
        for (Board b : m2) {
            b.finalizeSuccessRate();
        }
        out.print(new File(Generate.FILE_PREFIX + "2.txt"));
    }
    public static void solve(Board[] bottomLayer, Board[] topLayer, int diff) {
        double chosenSr = Board.sr1;
        if (diff == 2)
            chosenSr = Board.sr2;
        for (Board b : bottomLayer) {
            for (int move = 0; move < 4; move++) {
                int pmzc = Board.postmergeZeroCt(b.getName(), move);
                Map<Long, Integer> children = b.getChildren(move, diff);
                for (Map.Entry<Long, Integer> child : children.entrySet()) {
                    Board target = get(topLayer, child.getKey());
                    if (target != null) {
                        b.addSuccessRate(move, child.getValue() * target.getSuccessRate() * chosenSr / pmzc);
//                        System.out.println(target.getSuccessRate() * chosenSr / pmzc);
                    }
                }
            }
        }
/*        if (bottomLayer[0].getSum() == 512) { This stuff is used to force certain formations.
            for (Board b : bottomLayer) {
                String formation = ((Board3x3) b).classifytf(6);
                if (!(formation.equals("Formation122") || formation.equals("Formation122"))) {
                    System.out.println("Zeroing \n" + b);
                    b.setSuccessRate(0, 0);
                    b.setSuccessRate(1, 0);
                    b.setSuccessRate(2, 0);
                    b.setSuccessRate(3, 0);
                    ((Board3x3) b).finalSuccessRate = 0.0;
                    b.finalizeSuccessRate();
                    System.out.println("To " + b.getSuccessRate() + "\n");
                }
            }
        } */
    }
    public static void  fill(Board[] layer, Layer actualLayer) {
        if (MODE == 1) {
            int idx = 0;
            for (LayerNode n : actualLayer.layer)
                layer[idx++] = new Board3x3(n.name, n.sr);
        }
    }
    public static Board get(Board[] layer, long name) throws NullPointerException {
        if (layer == null || layer.length == 0)
            throw new NullPointerException();
        name = Board3x3.getSmallestSymmetry(name);
        return binarySearch(layer, name, 0, layer.length - 1);
    }
    private static Board binarySearch(Board[] layer, long name, int pos1, int pos2) {
        if (pos1 == pos2) {
            if (layer[pos1].getName() == name)
                return layer[pos1];
            return null;
        }
        int mid = (pos1 + pos2) >>> 1;
        Board b = layer[mid];
        long value = b.getName();
        if (name < value) {
            return binarySearch(layer, name, 0, mid);
        }
        else if (name > value) {
            return binarySearch(layer, name, mid + 1, pos2);
        }
        return b;
    }

}