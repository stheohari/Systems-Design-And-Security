import {useContext} from "react";
import { ModuleContext } from "./contexts/ModuleContext.jsx";
import {Button, Card, Form} from "react-bootstrap";
import {Link, useParams} from "react-router-dom";
import { UserContext } from "./contexts/UserContext.jsx";

const ModuleView = () => {
    const code = useParams().code;
    // const user = useContext(UserContext)
    const module = useContext(ModuleContext).find(mod => mod.getCode() === code);

    // if (user.role === "module-lead" && module.getModuleLeadId() !== user.id) {
        return (
            <Form className={"content module-view"} style={{display: 'flex', flexDirection: 'column', justifyContent: 'space-between'}}>
                <h2>Edit Module Details</h2>
                <label htmlFor={"moduleTitle"}>Module Title:</label>
                <Form.Control className={"ins"} type="text" id={"moduleTitle"} defaultValue={module.getName()} />

                <label htmlFor={"moduleCode"}>Module Code:</label>
                <Form.Control className={"ins"} type="text" id={"moduleCode"} defaultValue={module.getCode()} />

                <label htmlFor={"moduleLeadId"}>Module Lead ID:</label>
                <Form.Control className={"ins"} type="text" id={"moduleLeadId"} defaultValue={module.getModuleLeadId()} />

                <label htmlFor={"moderators"}>Module Moderator IDs(s):</label>
                <Form.Control className={"ins"} as="textarea" id={"moderators"} defaultValue={module.getModeratorId()} rows={5} />

                <Link to={"/"} style={{marginTop: "1rem", alignSelf: "center"}}>
                    <Button variant={"flat"} type={"submit"} style={{ border: "solid 2px white"}}>Save Changes</Button>
                </Link>
            </Form>
        );
    // } else {
    //     return (
    //         <Card className={"content module-view"}>
    //             <h2>{module.getTitle()}</h2>
    //             <p>{module.getDescription()}</p>
    //             <p>Module Code: {module.getCode()}</p>
    //             <p>Module Lead ID: {module.getModuleLeadId()}</p>
    //         </Card>
    //     );
    // }
}

export default ModuleView;