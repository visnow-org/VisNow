# Module: Segmented Surfaces

---

Maps volumetric data creating surface of constant data values.


![module_box](images/module_image_org.visnow.vn.lib.basic.mappers.SegmentedSurfaces.png "image_tooltip")


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <font color="#0000ff">VNField</font> |  | Regular Field 3D <br>scalar component<br> |
| threshold | <font color="#aaaaaa">Float</font> |  |  |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| isosurfaceField | <font color="#8800ff">VNIrregularField</font> |  |  |
| outObj | <font color="#ee0000">VNGeometryObject</font> | Output of geometry object for 3D rendered volume |  |


---

