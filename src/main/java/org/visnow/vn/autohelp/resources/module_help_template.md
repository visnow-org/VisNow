# Module: <$ module.name $>

---

<$ module.description $>


![module_box](images/<$ module.image $> "image_tooltip")


| input port      | type                                 | description                                | data acceptors                                                         |
|-----------------|--------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
<% for varPort in module.inputs %>
| <$ varPort.name $> | <font color="<$ varPort.color $>"><$ varPort.type $></font> | <$ varPort.description $> | <$ varPort.acceptors $> |
<% endfor %>


| output port     | type                                          | description                                | data schemas                                                           |
|-----------------|-----------------------------------------------|--------------------------------------------|------------------------------------------------------------------------|
<% for varPort in module.outputs %>
| <$ varPort.name $> | <font color="<$ varPort.color $>"><$ varPort.type $></font> | <$ varPort.description $> | <$ varPort.schemas $> |
<% endfor %>

---

