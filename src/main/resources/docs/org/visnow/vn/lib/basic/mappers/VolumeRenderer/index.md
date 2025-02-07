# Module: Volume Renderer

---

Maps volumetric data using volume rendering algorithm.


![module_box](images/module_image_org.visnow.vn.lib.basic.mappers.VolumeRenderer.png "image_tooltip")


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <font color="#0000ff">VNField</font> | Input for volume data to render | [Large] Field <br> |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| croppedField | <font color="#0088ff">VNRegularField</font> | Output of cropped field | Regular Field 3D with affine geometry <br> |
| outObj | <font color="#ee0000">VNGeometryObject</font> | Output of geometry object for 3D rendered volume |  |


---

