import React, {useState} from 'react';
import {Alert, Button, Platform, StyleSheet, Text, TextInput, View} from 'react-native';
import 'expo-dev-client';
import {StatusBar} from 'expo-status-bar';

export default function App() {
    const [username, setUsername] = useState('');
    let url = `http://10.0.2.2:8090/users/register?username=${encodeURIComponent(username)}`;
    if (Platform.OS === "web") {
        url = `http://localhost:8090/users/register?username=${encodeURIComponent(username)}`;
    }

    const showAlert = (title: string, message: string) => {
        if (Platform.OS === "web") {
            window.alert(`${title}\n${message}`);
        } else {
            Alert.alert(title, message);
        }
    };
    const handleSubmit = async () => {
        if (!username.trim()) {
            showAlert('Error', 'Username cannot be empty');
            return;
        }

        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
            });

            if (response.ok) {
                showAlert('Success', 'Username submitted successfully!');
                setUsername('');
            } else {
                showAlert('Error', 'Failed to submit username');
            }
        } catch (error) {
            showAlert('Error', 'Could not connect to the server');
        }
    };

    return (
        <View style={styles.container}>
            <Text style={styles.title}>Enter Your Username</Text>
            <TextInput
                style={styles.input}
                placeholder="Username"
                value={username}
                onChangeText={setUsername}
            />
            <Button title="Submit" onPress={handleSubmit} />
            <StatusBar style="auto" />
        </View>
    );
}

const styles = StyleSheet.create({
    container: {
        flex: 1,
        justifyContent: 'center',
        alignItems: 'center',
        backgroundColor: '#fff',
        padding: 20,
    },
    title: {
        fontSize: 20,
        marginBottom: 10,
    },
    input: {
        width: '80%',
        height: 40,
        borderWidth: 1,
        borderColor: '#ccc',
        borderRadius: 5,
        paddingHorizontal: 10,
        marginBottom: 10,
    },
});
