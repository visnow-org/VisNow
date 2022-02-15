/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.visnow.vn.geometries.utils;

import java.awt.Color;
import org.visnow.jlargearrays.ByteLargeArray;
import org.visnow.jlargearrays.LargeArray;
import org.visnow.jscic.dataarrays.CategoryDescription;
import org.visnow.vn.system.main.VisNow;

/**
 *
 * @author know
 */
public class CategoryMapper
{
    private static class Map implements Runnable
    {
        private final LargeArray data;
        private final byte[][] dataColors;
        private final int[] index;
        private final byte[] colors;
        private final int nThreads;
        private final int iThread;

        public Map(LargeArray data, CategoryDescription[] categories, int[] index, byte[] colors, int nThreads, int iThread)
        {
            this.data = data;
            dataColors = new byte[categories.length][4];
            for (int i = 0; i < categories.length; i++) {
                Color c = categories[i].getColor();
                dataColors[i][0] = (byte)(0xff & c.getRed());
                dataColors[i][1] = (byte)(0xff & c.getGreen());
                dataColors[i][2] = (byte)(0xff & c.getBlue());
                dataColors[i][3] = (byte)(0xff & c.getAlpha());
            }
            this.index = index;
            this.colors = colors;
            this.nThreads = nThreads;
            this.iThread = iThread;
        }

        @Override
        public void run()
        {
            int n = (int)data.length();
            for (int i = (n * iThread) / nThreads; i < (n * (iThread + 1)) / nThreads; i++) {
                int k = data.getInt(i);
                if (k < 0 || k >= index.length)
                    k = 0;
                else
                    k = index[k] + 1;
                System.arraycopy(dataColors[k], 0, colors, 4 * i, 4);
            }
        }
    }

    public static byte[] map(LargeArray data, CategoryDescription[] categories, int[] index, byte[] colors)
    {
        byte[] col = colors != null && colors.length == 4 * data.length() ? colors :
                     new byte[4 * (int)data.length()];
        int nThreads = VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++)
            workThreads[iThread]
                = new Thread(new Map(data, categories, index, col, nThreads, iThread));
        for (int iThread = 0; iThread < nThreads; iThread++)
            workThreads[iThread].start();
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
        return col;
    }

    private static class MapIndexed implements Runnable
    {
        private final long[] indices;
        private final LargeArray data;
        private final byte[][] dataColors;
        private final int[] index;
        private final byte[] colors;
        private final int nThreads;
        private final int iThread;

        public MapIndexed(long[] indices, LargeArray data,
                          CategoryDescription[] categories, int[] index,
                          byte[] colors, int nThreads, int iThread)
        {
            this.indices = indices;
            this.data = data;
            dataColors = new byte[categories.length][4];
            for (int i = 0; i < categories.length; i++) {
                Color c = categories[i].getColor();
                dataColors[i][0] = (byte)(0xff & c.getRed());
                dataColors[i][1] = (byte)(0xff & c.getGreen());
                dataColors[i][2] = (byte)(0xff & c.getBlue());
                dataColors[i][3] = (byte)(0xff & c.getAlpha());
            }
            this.index = index;
            this.colors = colors;
            this.nThreads = nThreads;
            this.iThread = iThread;
        }

        @Override
        public void run()
        {
            int n = indices.length;
            for (int i = (n * iThread) / nThreads; i < (n * (iThread + 1)) / nThreads; i++) {
                int k = data.getInt(indices[i]);
                if (k < 0 || k >= index.length)
                    k = 0;
                else
                    k = index[k] + 1;
                System.arraycopy(dataColors[k], 0, colors, 4 * i, 4);
            }
        }
    }

    public static ByteLargeArray map(LargeArray data,
                                     CategoryDescription[] categories, int[] index,
                                     ByteLargeArray colors)
    {
        return new ByteLargeArray(map(data, categories, index, colors.getByteData()));
    }

    public static byte[] mapIndexed(long[] indices, LargeArray data,
                                    CategoryDescription[] categories, int[] index,
                                    byte[] colors)
    {
        byte[] col = colors != null && colors.length == 4 * indices.length ? colors :
                     new byte[4 * (int)indices.length];
        int nThreads = VisNow.availableProcessors();
        Thread[] workThreads = new Thread[nThreads];
        for (int iThread = 0; iThread < nThreads; iThread++)
            workThreads[iThread]
                = new Thread(new MapIndexed(indices, data, categories, index, col, nThreads, iThread));
        for (int iThread = 0; iThread < nThreads; iThread++)
            workThreads[iThread].start();
        for (Thread workThread : workThreads)
            try {
                workThread.join();
            } catch (InterruptedException e) {
            }
        return col;
    }

    private CategoryMapper()
    {
    }

}
