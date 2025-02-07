# Module: Stationary Flow Visualization

---

Creates streamlines of a vector field and optionally animates them


![module_box](images/module_image_org.visnow.vn.lib.basic.mappers.FlowVisualization.png "image_tooltip")


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <font color="#0000ff">VNField</font> | Input vector field for streamlines | Field <br>veclen=3 component<br>Field <br>veclen=2 component<br> |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| streamlinesField | <font color="#8800ff">VNIrregularField</font> | output of streamlines field |  |
| outObj | <font color="#ee0000">VNGeometryObject</font> | complete animated geometry |  |


---

