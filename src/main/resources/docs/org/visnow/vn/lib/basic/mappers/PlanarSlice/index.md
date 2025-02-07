# Module: Planar Slice

---

outputs a planar slice of a field as an irregular field and an interpolated regular field; optionally outputs a series of slices


![module_box](images/module_image_org.visnow.vn.lib.basic.mappers.PlanarSlice.png "image_tooltip")


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <font color="#0000ff">VNField</font> |  | Regular Field 3D <br>Irregular Field <br> |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| currentOutField | <font color="#8800ff">VNIrregularField</font> |  | <br> |
| accumulatedOutField | <font color="#8800ff">VNIrregularField</font> |  | <br> |
| outObj | <font color="#ee0000">VNGeometryObject</font> | Output of geometry object for 3D rendered volume |  |


---

