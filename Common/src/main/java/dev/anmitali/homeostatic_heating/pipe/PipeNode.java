package dev.anmitali.homeostatic_heating.pipe;

public final class PipeNode {

    private boolean fastened;

    public PipeNode(boolean fastened) {
        this.fastened = fastened;
    }

    public boolean isFastened() {
        return fastened;
    }

    public void setFastened(boolean fastened) {
        this.fastened = fastened;
    }

}
