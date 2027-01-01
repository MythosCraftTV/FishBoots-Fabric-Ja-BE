package net.flyingfishboots;

final class CatapultState {
    boolean wasSubmerged;
    boolean armed;
    boolean fallProtected;
    int submergedTicks;
    int cooldown;
    int airTicks;
    double lastY;
    double launchY;

    CatapultState(double y) {
        this.lastY = y;
    }
}
