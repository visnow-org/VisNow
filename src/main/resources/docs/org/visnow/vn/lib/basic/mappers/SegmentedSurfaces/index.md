# Module: Segmented Surfaces

---

Maps volumetric data creating surface of constant data values.


![module_box](images/module_image_org.visnow.vn.lib.basic.mappers.SegmentedSurfaces.png)


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <span class="vnfield">VNField</span> |  | Regular Field 3D <br>scalar component<br> |
| threshold | <font color="#aaaaaa">Float</span> |  |  |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| isosurfaceField | <span class="vnirregularfield">VNIrregularField</span> |  |  |
| outObj | <span class="vngeometryobject">VNGeometryObject</span> | Output of geometry object for 3D rendered volume |  |


---

