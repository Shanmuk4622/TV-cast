package com.directcast.common;

public final class Profiles {
    public static final String[] LABELS={"Low • 480p / 24","Balanced • 720p / 30","High • 1080p / 30","Smooth • 720p / 60","Maximum • 1080p / 60"};
    public static final int[] FPS={24,30,30,60,60}, RATE={1100000,3000000,6000000,6000000,10000000};
    public static int[] fit(int w,int h,int index,int alignW,int alignH) {
        int shortEdge=new int[]{480,720,1080,720,1080}[index];
        double scale=Math.min(1,Math.min((double)shortEdge/Math.min(w,h),
                shortEdge*16.0/9/Math.max(w,h)));
        return new int[]{(int)(w*scale/alignW)*alignW,(int)(h*scale/alignH)*alignH};
    }
    public static int lower(int i) { return new int[]{-1,0,1,1,2}[i]; }
}
