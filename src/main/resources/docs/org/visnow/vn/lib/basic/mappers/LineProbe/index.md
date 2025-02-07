# Module: Line Probe

---

outputs a linear probe of a field as an irregular field and an interpolated regular field; optionally outputs a series of slices and displays graphs of probed values


![module_box](images/module_image_org.visnow.vn.lib.basic.mappers.LineProbe.png "image_tooltip")


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <font color="#0000ff">VNField</font> |  | Field <br>Field <br>Regular Field 2D <br> |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| currentOutField | <font color="#8800ff">VNIrregularField</font> |  |  |
| currentRegularOutField | <font color="#0088ff">VNRegularField</font> |  |  |
| accumulatedOutField | <font color="#8800ff">VNIrregularField</font> |  |  |
| outObj | <font color="#ee0000">VNGeometryObject</font> | complete animated geometry |  |


---

