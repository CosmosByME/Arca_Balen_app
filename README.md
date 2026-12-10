U2410015 - Abdusamatov Muslim (server_client)
U2510245 - Egamov Muhammad (navigation, screens, Main.java)
U2510250 - Saidjanov Jaxongir (db)
U2510229 - Sodiqov Abdujalil (menu)
U2510107 - Jurayev Abdurrahmon (admin, assistant)

```sh
export PATH_TO_FX="/path/to/javafx-sdk/lib"
mkdir -p out
javac --module-path "$PATH_TO_FX" --add-modules javafx.controls \
  -cp "lib/mysql-connector-j-26.7.0.jar" -d out \
  $(find admin assistant db menu navigation screens server_client -name '*.java') Main.java

# Terminal 1
java -cp "out:lib/mysql-connector-j-26.7.0.jar" server_client.Server

# Terminal 2
java --module-path "$PATH_TO_FX" --add-modules javafx.controls \
  -cp "out:lib/mysql-connector-j-26.7.0.jar" Main
```
