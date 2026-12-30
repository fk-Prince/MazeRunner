package Adventure;

public class Prop {
    public int type, col, row, index;
    public boolean opened;

    public Prop(int type, int col, int row, int index) {
        this.type = type;
        this.col = col;
        this.row = row;
        this.index = index;
    }
}
