import ModuleCard from "./ModuleCard.jsx";

// component for home view
const Home = () => {

    const modules =
        // user.modules ||
        [];

    return (
        <div className={"content"}>
            <h1>Your Modules</h1>
            {modules.map(function(module, index) {
                return <ModuleCard key={index} module={module}/>
            })}
        </div>
    );
}

export default Home;