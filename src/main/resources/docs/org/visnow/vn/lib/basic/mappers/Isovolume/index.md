# Module: Isovolume

---

Cuts subvolume consisting of all points with component values above/below threshold


![module_box](images/module_image_org.visnow.vn.lib.basic.mappers.Isovolume.png "image_tooltip")


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <font color="#0000ff">VNField</font> | Input for data field to extract isosurface | Regular Field <br>scalar component<br>Irregular Field <br>scalar component<br>with 3D cells<br>Irregular Field <br>scalar component<br> |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| outField | <font color="#8800ff">VNIrregularField</font> | Output for surface field | Irregular Field <br>0 cell sets<br>with TRIANGLE cells<br> |
| outObj | <font color="#ee0000">VNGeometryObject</font> |  |  |


---

