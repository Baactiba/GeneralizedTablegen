package GeneralizedTablegen;
import java.io.*;
import java.nio.ByteBuffer;
public class LayerNode
{
    public long name;
    public double sr;
    public LayerNode(FileInputStream in) throws IOException {
        ByteBuffer bb = ByteBuffer.wrap(in.readNBytes(16));
        name = bb.getLong();
        sr = bb.getDouble();
    }
    public LayerNode(long name, double sr) {
        this.name = name;
        this.sr = sr;
    }
    public void out(FileOutputStream out) throws IOException {
        ByteBuffer bb = ByteBuffer.allocate(16);
        bb.putLong(name);
        bb.putDouble(sr);
        out.write(bb.array());
    }
    public String toString() {
        return "LayerNode " + name + " " + sr;
    }
}