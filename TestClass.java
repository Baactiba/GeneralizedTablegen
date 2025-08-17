package GeneralizedTablegen;
import java.io.*;
import java.util.*;
public class TestClass
{
    public static void main (String[] args) throws IOException {

        int mct = 0;

        Layer gamble = new Layer(new File(Generate.FILE_PREFIX + "512.txt"));
        for (LayerNode node : gamble.layer) {
            String formation = new Board3x3(node.name).classifytf(6);
            System.out.println(node.sr);
            if (node.sr > 0 && !formation.equals("Formation123")) {
                node.sr = 0;
                mct++;
            }
        }
        gamble.print(new File(Generate.FILE_PREFIX + "512.txt"));
        System.out.println(mct);
    }
}