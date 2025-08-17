package GeneralizedTablegen;
import com.koloboke.collect.set.LongSet;
import com.koloboke.collect.set.hash.HashLongSets;

import java.io.*;
import java.util.HashSet;

public class Generate
{
    
    static String FILE_PREFIX;
    static int lastUnemptyLayer = 0;

    public static void main (String[] args) throws IOException {

        initLayers();
        generateAll(2);

    }
    public static void initLayers() throws IOException {
        if (Solver.MODE == 1) { // 3x3 initialization
            HashSet<Long> two = new HashSet<>();
            HashSet<Long> three = new HashSet<>();
            HashSet<Long> four = new HashSet<>();
            for (int x = 0; x < 8; x++)
                for (int y = x + 1; y < 9; y++) {
                    int[] arr = new int[9];
                    arr[x] = 1;
                    arr[y] = 1;
                    Board3x3 hi = new Board3x3(arr);
                    two.add(hi.getSmallestSymmetry());
                    arr[x] = 2;
                    hi = new Board3x3(arr);
                    three.add(hi.getSmallestSymmetry());
                    arr[y] = 2;
                    hi = new Board3x3(arr);
                    four.add(hi.getSmallestSymmetry());
                    arr[x] = 1;
                    hi = new Board3x3(arr);
                    three.add(hi.getSmallestSymmetry());
                }
            Layer layerTwo = new Layer(two);
            Layer layerThree = new Layer(three);
            Layer layerFour = new Layer(four);
            layerTwo.print(new File(FILE_PREFIX + "2.txt"));
            layerThree.print(new File(FILE_PREFIX + "3.txt"));
            layerFour.print(new File(FILE_PREFIX + "4.txt"));
        }
    }
    public static void generateAll(int start) throws IOException {
        boolean going = true;
        while (going) {

            Everything.stuffs.setText("Generating " + start);
            Everything.stuffs.setCaretPosition(Everything.stuffs.getDocument().getLength());

//            System.out.println("Size of layer " + start + ": " + new Layer(new File(FILE_PREFIX + start + ".txt")).layer.length);
            going = going && generate(start, start + 1);
            going = going && generate(start, start++ + 2);
            if (start == 9999)
                return;
        }
    }
    public static boolean generate(int f1, int f2) throws IOException {
        Layer l1 = new Layer(new File(FILE_PREFIX + f1 + ".txt"));
        if (l1.layer.length == 0)
            return false;
        Layer l2;
        File f = new File(FILE_PREFIX + f2 + ".txt");
        if (f.exists()) {
            l2 = new Layer(new File(FILE_PREFIX + f2 + ".txt"));
        }
        else {
            l2 = new Layer(0);
        }
        int diff = f2 - f1;
        if (diff == 2)
            System.out.println("Size of layer " + f1 + ": " + l1.layer.length);
        LongSet names2 = HashLongSets.newMutableSet();
        for (LayerNode node : l2.layer)
            names2.add(node.name);
        for (LayerNode node : l1.layer)
            if (node.sr == -1) {
                names2.addAll(Board.children(node.name, diff));
            }
        l2 = new Layer(names2.size());
        int idx = 0;
        for (long l : names2) {
            l2.layer[idx++] = new LayerNode(l, Board.score(l));
        }
        if (diff == 1)
            l2.sort();
        l2.print(new File(FILE_PREFIX + f2 + ".txt"));
        if (l2.layer.length > 0 && f2 > lastUnemptyLayer)
            lastUnemptyLayer = f2;
        return true;
    }
}