# Module: Line Probe

---

outputs a linear probe of a field as an irregular field and an interpolated regular field; optionally outputs a series of slices and displays graphs of probed values


![module_box](images/module_image_org.visnow.vn.lib.basic.mappers.LineProbe.png)


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <span class="vnfield">VNField</span> |  | Field <br>Field <br>Regular Field 2D <br> |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| currentOutField | <span class="vnirregularfield">VNIrregularField</span> |  |  |
| currentRegularOutField | <span class="vnregularfield">VNRegularField</span> |  |  |
| accumulatedOutField | <span class="vnirregularfield">VNIrregularField</span> |  |  |
| outObj | <span class="vngeometryobject">VNGeometryObject</span> | complete animated geometry |  |


---

