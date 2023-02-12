/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved. 
 * 
 *  DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *  This code is free software; you can redistribute it and/or modify it
 *  under the terms of the GNU General Public License version 3, 
 *  or (at your option) any later version, as published by the Free Software Foundation.  
 *  The authors designate this particular file as subject to the "Classpath" exception 
 *  as provided in the LICENSE file that accompanied this code.
 *
 *  This code is distributed in the hope that it will be useful, but WITHOUT
 *  ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 *  FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 *  version 3 for more details (a copy is included in the LICENSE file that
 *  accompanied this code).
 *
 *  You should have received a copy of the GNU General Public License version 3
 *  along with this work; if not, see http://www.gnu.org/licenses/gpl-3.0.txt 
 *
 *  Please contact visnow.org or visit www.visnow.org if you need additional information or
 *  have any questions.
 *
 */

package org.visnow.vn.lib.utils.numeric;

/**
 *
 * @author Krzysztof S. Nowinski, University of Warsaw ICM
 */
public class ShortScalarHeapSort
{

    private short[] sortedItems;
    private int[] indices;
    private int len;
    private int n;
    private int left;
    private int right;
    private int largest;

    public ShortScalarHeapSort(short[] sortedItems, int[] indices)
    {
        if (indices.length != sortedItems.length) {
            System.out.println("bad table lengths");
            return;
        }
        this.sortedItems = sortedItems;
        this.indices = indices;
        n = len = indices.length;
    }

    private void buildheap(short[] a)
    {
        n = len - 1;
        for (int i = n / 2; i >= 0; i--)
            maxheap(a, i);
    }

    private void maxheap(short[] a, int i)
    {
        left = 2 * i;
        right = 2 * i + 1;
        if (left <= n && sortedItems[left] > sortedItems[i])
            largest = left;
        else
            largest = i;

        if (right <= n && sortedItems[right] > sortedItems[largest])
            largest = right;
        if (largest != i) {
            exchange(i, largest);
            maxheap(a, largest);
        }
    }

    private void exchange(int i, int j)
    {
        short t;
        t = sortedItems[i];
        sortedItems[i] = sortedItems[j];
        sortedItems[j] = t;

        int u = indices[i];
        indices[i] = indices[j];
        indices[j] = u;

    }

    public void sort()
    {
        buildheap(sortedItems);

        for (int i = n; i > 0; i--) {
            exchange(0, i);
            n -= 1;
            maxheap(sortedItems, 0);
        }
    }

    public static void main(String[] args)
    {
        for (int n = 1000; n <= 10000000; n *= 10) {
            short[] t = new short[n];
            int[] ind = new int[n];
            for (int i = 0; i < t.length; i++)
                t[i] = (short) (Math.random() * Short.MAX_VALUE);
            for (int i = 0; i < ind.length; i++)
                ind[i] = i;
            ShortScalarHeapSort hs = new ShortScalarHeapSort(t, ind);
            long s = System.currentTimeMillis();
            hs.sort();
            System.out.printf("%6d %7d%n", n, System.currentTimeMillis() - s);
            if (n == 1000)
                for (int i = 0; i < n; i++)
                    System.out.printf("%3d %3d%n", ind[i], t[i]);
        }
    }
}
