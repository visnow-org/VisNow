# Module: Time Select/animate

---

Selects a time moment from dtime dependent data, animates time dependent data over time.


![module_box](images/module_image_org.visnow.vn.lib.basic.mappers.ObjectFlow.png "image_tooltip")


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <font color="#0000ff">VNField</font> | Input for data field with time frames | Field with time frames <br> |
| timeMoment | <font color="#aaaaaa">Float</font> |  |  |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| outRegularField | <font color="#0088ff">VNRegularField</font> |  | Regular Field <br> |
| outIrregularField | <font color="#8800ff">VNIrregularField</font> |  | Irregular Field <br> |
| outPointField | <font color="#8888ff">VNPointField</font> |  | Point Field <br> |
| outObj | <font color="#ee0000">VNGeometryObject</font> | complete animated geometry |  |


---

