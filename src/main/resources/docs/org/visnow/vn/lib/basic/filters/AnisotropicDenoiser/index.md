# Module: Anisotropic Denoiser

---

a toolkit for anisotropic denoising of 1D/2D/3D fields


![module_box](images/module_image_org.visnow.vn.lib.basic.filters.AnisotropicDenoiser.png "image_tooltip")


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <font color="#0088ff">VNRegularField</font> |  | Regular Field 2D with affine geometry <br>scalar component<br>Regular Field 3D with affine geometry <br>scalar component<br> |
| anisotropyField | <font color="#0088ff">VNRegularField</font> |  | Regular Field 2D with affine geometry <br>scalar component<br>Regular Field 3D with affine geometry <br>scalar component<br> |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| outField | <font color="#0088ff">VNRegularField</font> |  | Regular Field 2D with affine geometry <br>scalar component<br>Regular Field 3D with affine geometry <br>scalar component<br> |
| weights | <font color="#0088ff">VNRegularField</font> |  | Regular Field 2D with affine geometry <br>scalar component<br>Regular Field 3D with affine geometry <br>scalar component<br> |
| outObj | <font color="#ee0000">VNGeometryObject</font> |  |  |


---

