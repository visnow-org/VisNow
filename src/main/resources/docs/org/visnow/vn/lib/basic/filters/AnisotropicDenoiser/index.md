# Module: Anisotropic Denoiser

---

a toolkit for anisotropic denoising of 1D/2D/3D fields


![module_box](images/module_image_org.visnow.vn.lib.basic.filters.AnisotropicDenoiser.png)


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <span class="vnregularfield">VNRegularField</span> |  | Regular Field 2D with affine geometry <br>scalar component<br>Regular Field 3D with affine geometry <br>scalar component<br> |
| anisotropyField | <span class="vnregularfield">VNRegularField</span> |  | Regular Field 2D with affine geometry <br>scalar component<br>Regular Field 3D with affine geometry <br>scalar component<br> |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| outField | <span class="vnregularfield">VNRegularField</span> |  | Regular Field 2D with affine geometry <br>scalar component<br>Regular Field 3D with affine geometry <br>scalar component<br> |
| weights | <span class="vnregularfield">VNRegularField</span> |  | Regular Field 2D with affine geometry <br>scalar component<br>Regular Field 3D with affine geometry <br>scalar component<br> |
| outObj | <span class="vngeometryobject">VNGeometryObject</span> |  |  |


---

