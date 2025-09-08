import React from 'react';
import { View, Button, StyleSheet, StatusBar, useColorScheme, NativeModules } from 'react-native';
import { SafeAreaProvider, useSafeAreaInsets } from 'react-native-safe-area-context';

type FBModuleType = {
  openFBActivity: () => void;
  sendToFB: (method: string, data: any) => Promise<void>;
};

const { FBModule } = NativeModules as { FBModule: FBModuleType };

function App() {
  const isDarkMode = useColorScheme() === 'dark';

  return (
    <SafeAreaProvider>
      <StatusBar barStyle={isDarkMode ? 'light-content' : 'dark-content'} />
      <AppContent />
    </SafeAreaProvider>
  );
}

function AppContent() {
  const safeAreaInsets = useSafeAreaInsets();

  const openFbSDK = () => {
    FBModule.openFBActivity();
  };

  const sendToFbSDK = async () => {
    try {
      await FBModule.sendToFB('userData', { userId: 123, name: 'John' });
    } catch (error) {
      console.error('Error sending to FB:', error);
    }
  };

  return (
    <View
      style={[
        styles.container,
        { paddingTop: safeAreaInsets.top, paddingBottom: safeAreaInsets.bottom },
      ]}>
      <Button title="Open FB SDK Screen" onPress={openFbSDK} />
      {/* <View style={{ marginTop: 16 }}>
        <Button title="Send Data to FB SDK" onPress={sendToFbSDK} />
      </View> */}
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
});

export default App;
