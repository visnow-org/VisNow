# Module: Differential Operations

---

Differential operations (gradient, rot, div) computed for regular field by central differences. Time derivatives for both regular and irregular fields


![module_box](images/module_image_org.visnow.vn.lib.basic.filters.DifferentialOperations.png "image_tooltip")


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| inField | <font color="#0000ff">VNField</font> |  | [Large] Regular Field <br>Field with time frames <br> |



| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
| outRegularField | <font color="#0088ff">VNRegularField</font> |  | Regular Field <br> |
| outIrregularField | <font color="#8800ff">VNIrregularField</font> |  | Irregular Field <br> |
| outPointField | <font color="#8888ff">VNPointField</font> |  | Point Field <br> |
| outObj | <font color="#ee0000">VNGeometryObject</font> |  |  |


---

