# Module: Interpolated Field Slice

---

outputs a planar slice of any type of 3D field (regular or irregular) interpolated to a regular 2D field


![module_box](images/module_image_org.visnow.vn.lib.basic.mappers.InterpolatedSlice.png "image_tooltip")


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <font color="#0000ff">VNField</font> |  | Regular Field 3D <br>Irregular Field <br> |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| outField | <font color="#0088ff">VNRegularField</font> |  | Regular Field 2D <br> |
| outObj | <font color="#ee0000">VNGeometryObject</font> | Output of geometry object for 3D rendered volume |  |


---

