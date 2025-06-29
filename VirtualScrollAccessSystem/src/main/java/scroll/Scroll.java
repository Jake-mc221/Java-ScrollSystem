package scroll;

public class Scroll {
    private int scrollID;
    private String scrollName;
    private byte[] binaryFile;

    public Scroll(String scrollName, byte[] binaryFile) {
        this.scrollName = scrollName;
        this.binaryFile = binaryFile;
    }

    public String getScrollName() {
        return scrollName;
    }

    public void setScrollName(String scrollName) {
        this.scrollName = scrollName;
    }

    public int getScrollID() {
        return scrollID;
    }

    public void setScrollID(int scrollID) {
        this.scrollID = scrollID;
    }

    public byte[] getBinaryFile() {
        return binaryFile;
    }

    public void setBinaryFile(byte[] binaryFile) {
        this.binaryFile = binaryFile;
    }
}
