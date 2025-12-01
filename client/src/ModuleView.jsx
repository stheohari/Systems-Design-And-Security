import {useContext} from "react";
import { ModuleContext } from "./contexts/ModuleContext.jsx";
import {Button, Card, Form} from "react-bootstrap";
import {Link, useParams} from "react-router-dom";
import { UserContext } from "./contexts/UserContext.jsx";

const ModuleView = () => {
    const code = useParams().code;
    // const user = useContext(UserContext)
    const module = useContext(ModuleContext).find(mod => mod.getCode() === code);

    const updateModule = () => {
        return () => {
            const updatedTitle = document.getElementById("moduleTitle").value;
            const updatedModuleLeadId = document.getElementById("moduleLeadId").value;
            const updatedModerators = document.getElementById("moderators").value;
            console.log("Updating module with values:", updatedTitle, updatedModuleLeadId, updatedModerators);

            module.setName(updatedTitle);
            module.setModuleLeadId(updatedModuleLeadId);
            module.setModeratorId(updatedModerators);


            alert("Module updated successfully!");
        }
    }

    // if (user.role === "module-lead" && module.getModuleLeadId() !== user.id) {
        return (
            <Form className={"content module-view"} style={{display: 'flex', flexDirection: 'column', justifyContent: 'space-between'}}>
                <h2>Edit Module Details</h2>
                <label htmlFor={"moduleTitle"}>Module Title:</label>
                <input className={"ins"} type="text" id={"moduleTitle"} defaultValue={module.getName()} />

                <label htmlFor={"moduleLeadId"}>Module Lead ID:</label>
                <input className={"ins"} type="text" id={"moduleLeadId"} defaultValue={module.getModuleLeadId()} />

                <label htmlFor={"moderators"}>Module Moderator IDs(s):</label>
                <textarea className={"ins"} id={"moderators"} defaultValue={module.getModeratorId()} rows={5} />

                <Button variant={"flat"} type={"button"} onClick={updateModule()}>Save Changes</Button>

                <Link to={"/"} style={{marginTop: "1rem", alignSelf: "center"}}>
                    <Button variant={"flat"} type={"button"}>Exit Module Edit</Button>
                </ Link>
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