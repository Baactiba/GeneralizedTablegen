package GeneralizedTablegen;
import java.io.*;
import java.util.*;
public class Layer
{
    public LayerNode[] layer;
    public Layer(File f) throws IOException {
        long length = f.length();
        layer = new LayerNode[ (int) length / 16];
        FileInputStream fis = new FileInputStream(f);
        for (int x = 0; x < length / 16; x++)
            layer[x] = new LayerNode(fis);
    }
    public Layer(int size) {
        layer = new LayerNode[size];
    }
    public Layer(Board[] layerArr) {
        int idx = 0;
        layer = new LayerNode[layerArr.length];
        for (Board b : layerArr)
            layer[idx++] = new LayerNode(b.getName(), b.getSuccessRate());
    }
    public Layer(HashSet<Long> stuff) {
        layer = new LayerNode[stuff.size()];
        int i = 0;
        for (Long l : stuff)
            layer[i++] = new LayerNode(l, -1);
    }
    public void print(File f) throws IOException {
        FileOutputStream fos = new FileOutputStream(f);
        for (LayerNode node : layer)
            node.out(fos);
        fos.close();
    }
    public String toString() {
        StringBuilder ret = new StringBuilder("Layer:");
        for (LayerNode node : layer)
            ret.append(node.toString()).append("\n");
        return ret.toString();
    }
    public void sort() {
        mergeSort(layer);
    }
    public void mergeSort(LayerNode[] stuff) {
        if (stuff.length > 1) {
            int mid = stuff.length / 2;
            LayerNode[] left = new LayerNode[mid];
            LayerNode[] right = new LayerNode[stuff.length - mid];
            System.arraycopy(stuff, 0, left, 0, mid);
            System.arraycopy(stuff, mid, right, 0, stuff.length - mid);
            mergeSort(left);
            mergeSort(right);
            int p1 = 0;
            int p2 = 0;
            int idx = 0;
            while (p1 < left.length && p2 < right.length) {
                if (left[p1].name < right[p2].name) {
                    stuff[idx++] = left[p1++];
                }
                else {
                    stuff[idx++] = right[p2++];
                }
            }
            while (p1 < left.length) {
                stuff[idx++] = left[p1++];
            }
            while (p2 < right.length) {
                stuff[idx++] = right[p2++];
            }
        }
    }
}