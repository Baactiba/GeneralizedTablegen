package GeneralizedTablegen;
import java.util.*;
public interface Board
{
    static final double sr1 = 0.9;
    static final double sr2 = 0.1;
    long getName();                                 // returns associated long
    Set<Long> getChildren();
    Map<Long, Integer> getChildren(int direction, int val);  // directions 0-3
    Set<Long> getChildrenSpawn(int spawnVal);       // usually 1 or 2
    long merge(int direction);                      // directions 0-3, null if no change
    double getSuccessRate(int direction);           // accesses success rate array
    double getSuccessRate();                        // accesses final success rate
    void setSuccessRate(int direction, double d);   // accesses success rate array
    void addSuccessRate(int direction, double d);   // adds to success rate array
    void finalizeSuccessRate();                     // sets final success rate to max of array
    boolean isSuccess();                            // returns true if the board has met the win condition
    boolean isDead();                               // returns true if the board is dead
    int getZeroCt();                                // returns the zero count, or stores it and returns it
    int getSum();                                   // returns the sum, (OVER TWO)
    long getSmallestSymmetry();                     // returns the canonicalization of the board.
    long getRotation(int rot);                      // gets rotation in strategy of ThreeTileBT's similar method.

    int hashCode();
    boolean equals(Object o);

    static Set<Long> getChildren(long name, int adding) {
        return switch (Solver.MODE) {
            case 1 -> Board3x3.getChildrenSpawn(name, adding);
            default -> null;
        };
    }

    static Set<Long> children(long name, int adding) {
        return switch (Solver.MODE) {
            case 1 -> Board3x3.getChildrenSpawn(name, adding);
            default -> null;
        };
    }

    static double score(long name) {
        switch (Solver.MODE) {
            case 1: {
                Board3x3 temp = new Board3x3(name);
                if (temp.isSuccess())
                    return 1.0;
                else if (temp.isDead())
                    return 0.0;
                else
                    return -1.0;
            }
            default:
                return -2.0;
        }
    }

    static int postmergeZeroCt(long name, int dir) {
        if (Solver.MODE == 1) {
            Board3x3 temp = new Board3x3(name);
            temp = new Board3x3(temp.merge(dir));
            return temp.getZeroCt();
        }
        return -1;
    }
}