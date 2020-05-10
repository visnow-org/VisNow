//<editor-fold defaultstate="collapsed" desc=" COPYRIGHT AND LICENSE ">
/*
 *    VisNow
 *    Copyright (C) 2006-2019 University of Warsaw, ICM
 *    Copyright (C) 2020 onward visnow.org
 *    All rights reserved.
 *
 *  This file is part of GNU Classpath.
 *
 *  GNU Classpath is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; either version 2, or (at your option)
 *  any later version.
 *
 *  GNU Classpath is distributed in the hope that it will be useful, but
 *  WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *  General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with GNU Classpath; see the file COPYING.  If not, write to the
 *  University of Warsaw, Interdisciplinary Centre for Mathematical and
 *  Computational Modelling, Pawinskiego 5a, 02-106 Warsaw, Poland.
 *
 *  Linking this library statically or dynamically with other modules is
 *  making a combined work based on this library.  Thus, the terms and
 *  conditions of the GNU General Public License cover the whole
 *  combination.
 *
 *  As a special exception, the copyright holders of this library give you
 *  permission to link this library with independent modules to produce an
 *  executable, regardless of the license terms of these independent
 *  modules, and to copy and distribute the resulting executable under
 *  terms of your choice, provided that you also meet, for each linked
 *  independent module, the terms and conditions of the license of that
 *  module.  An independent module is a module which is not derived from
 *  or based on this library.  If you modify this library, you may extend
 *  this exception to your version of the library, but you are not
 *  obligated to do so.  If you do not wish to do so, delete this
 *  exception statement from your version.
 */
//</editor-fold>

package org.visnow.vn.lib.utils.fft;

import org.jtransforms.fft.FloatFFT_1D;
import org.jtransforms.fft.FloatFFT_2D;
import org.jtransforms.fft.FloatFFT_3D;
import org.visnow.jlargearrays.FloatLargeArray;
import org.visnow.jlargearrays.LargeArrayUtils;
import org.visnow.jscic.utils.ScalarMath;

/**
 * @author Bartosz Borucki (babor@icm.edu.pl)
 * Warsaw University, Interdisciplinary Centre
 * for Mathematical and Computational Modelling
 */
public class FftJ1Core extends FftCore
{

    private FloatFFT_1D fft1;
    private FloatFFT_2D fft2;
    private FloatFFT_3D fft3;

    /**
     * Creates a new <code>FftJ1Core</code> object.
     */
    public FftJ1Core()
    {
    }

    @Override
    public void fft_r2c(FloatLargeArray real, FloatLargeArray imag)
    {
        long length = real.length();
        FloatLargeArray a = new FloatLargeArray(2l * length, false);
        LargeArrayUtils.arraycopy(real, 0, a, 0, length);
        fft1 = null;
        fft1 = new FloatFFT_1D(length);
        fft1.realForwardFull(a);
        for (long i = 0; i < length; i++) {
            real.setFloat(i, a.getFloat(2 * i));
            imag.setFloat(i, a.getFloat(2 * i + 1));
        }
    }

    @Override
    public void fft_c2c(FloatLargeArray real, FloatLargeArray imag)
    {
        long length = real.length();
        FloatLargeArray a = new FloatLargeArray(2 * length);
        for (long i = 0; i < length; i++) {
            a.setFloat(2 * i, real.getFloat(i));
            a.setFloat(2 * i + 1, imag.getFloat(i));
        }
        fft1 = null;
        fft1 = new FloatFFT_1D(length);
        fft1.complexForward(a);
        for (long i = 0; i < length; i++) {
            real.setFloat(i, a.getFloat(2 * i));
            imag.setFloat(i, a.getFloat(2 * i + 1));
        }
    }

    @Override
    public void ifft(FloatLargeArray real, FloatLargeArray imag)
    {
        long length = real.length();
        FloatLargeArray a = new FloatLargeArray(2 * length);
        for (long i = 0; i < length; i++) {
            a.setFloat(2 * i, real.getFloat(i));
            a.setFloat(2 * i + 1, imag.getFloat(i));
        }
        fft1 = null;
        fft1 = new FloatFFT_1D(length);
        fft1.complexInverse(a, true);
        for (long i = 0; i < length; i++) {
            real.setFloat(i, a.getFloat(2 * i));
            imag.setFloat(i, a.getFloat(2 * i + 1));
        }
    }

    @Override
    public void fft2_r2c(FloatLargeArray real, FloatLargeArray imag, long nx, long ny)
    {
        long length = nx * ny;
        FloatLargeArray a = new FloatLargeArray(2 * length);
        LargeArrayUtils.arraycopy(real, 0, a, 0, length);
        fft2 = null;
        fft2 = new FloatFFT_2D(ny, nx);
        fft2.realForwardFull(a);
        for (long i = 0; i < length; i++) {
            real.setFloat(i, a.getFloat(2 * i));
            imag.setFloat(i, a.getFloat(2 * i + 1));
        }

    }

    @Override
    public void fft2_c2c(FloatLargeArray real, FloatLargeArray imag, long nx, long ny)
    {
        long length = nx * ny;
        FloatLargeArray a = new FloatLargeArray(2 * length);
        for (long i = 0; i < length; i++) {
            a.setFloat(2 * i, real.getFloat(i));
            a.setFloat(2 * i + 1, imag.getFloat(i));
        }
        fft2 = null;
        fft2 = new FloatFFT_2D(ny, nx);
        fft2.complexForward(a);
        for (long i = 0; i < length; i++) {
            real.setFloat(i, a.getFloat(2 * i));
            imag.setFloat(i, a.getFloat(2 * i + 1));
        }
    }

    @Override
    public void ifft2(FloatLargeArray real, FloatLargeArray imag, long nx, long ny)
    {
        long length = nx * ny;
        FloatLargeArray a = new FloatLargeArray(2 * length);
        for (long i = 0; i < length; i++) {
            a.setFloat(2 * i, real.getFloat(i));
            a.setFloat(2 * i + 1, imag.getFloat(i));
        }
        fft2 = null;
        fft2 = new FloatFFT_2D(ny, nx);
        fft2.complexInverse(a, true);
        for (long i = 0; i < length; i++) {
            real.setFloat(i, a.getFloat(2 * i));
            imag.setFloat(i, a.getFloat(2 * i + 1));
        }
    }

    @Override
    public void fft3_r2c(FloatLargeArray real, FloatLargeArray imag, long nx, long ny, long nz)
    {
        long length = nx * ny * nz;
        FloatLargeArray a = new FloatLargeArray(2 * length);
        LargeArrayUtils.arraycopy(real, 0, a, 0, length);
        fft3 = null;
        fft3 = new FloatFFT_3D(ny, nx, nz);
        fft3.realForwardFull(a);
        for (long i = 0; i < length; i++) {
            real.setFloat(i, a.getFloat(2 * i));
            imag.setFloat(i, a.getFloat(2 * i + 1));
        }

    }

    @Override
    public void fft3_c2c(FloatLargeArray real, FloatLargeArray imag, long nx, long ny, long nz)
    {
        long length = nx * ny * nz;
        FloatLargeArray a = new FloatLargeArray(2 * length);
        for (long i = 0; i < length; i++) {
            a.setFloat(2 * i, real.getFloat(i));
            a.setFloat(2 * i + 1, imag.getFloat(i));
        }
        fft3 = null;
        fft3 = new FloatFFT_3D(ny, nx, nz);
        fft3.complexForward(a);
        for (long i = 0; i < length; i++) {
            real.setFloat(i, a.getFloat(2 * i));
            imag.setFloat(i, a.getFloat(2 * i + 1));
        }
    }

    @Override
    public void ifft3(FloatLargeArray real, FloatLargeArray imag, long nx, long ny, long nz)
    {
        long length = nx * ny * nz;
        FloatLargeArray a = new FloatLargeArray(2 * length);
        for (long i = 0; i < length; i++) {
            a.setFloat(2 * i, real.getFloat(i));
            a.setFloat(2 * i + 1, imag.getFloat(i));
        }
        fft3 = null;
        fft3 = new FloatFFT_3D(ny, nx, nz);
        fft3.complexInverse(a, true);
        for (long i = 0; i < length; i++) {
            real.setFloat(i, a.getFloat(2 * i));
            imag.setFloat(i, a.getFloat(2 * i + 1));
        }
    }

}
